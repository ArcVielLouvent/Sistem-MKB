package com.josjis.mkb.service;

import com.josjis.mkb.domain.Admin;
import com.josjis.mkb.domain.JadwalJaga;
import com.josjis.mkb.domain.KoordinatorZookeeper;
import com.josjis.mkb.domain.Staff;
import com.josjis.mkb.domain.TukarShift;
import com.josjis.mkb.domain.enums.RoleStaff;
import com.josjis.mkb.domain.enums.Shift;
import com.josjis.mkb.domain.enums.StatusTukarShift;
import com.josjis.mkb.exception.ForbiddenException;
import com.josjis.mkb.exception.InvalidStateException;
import com.josjis.mkb.exception.ResourceNotFoundException;
import com.josjis.mkb.exception.ScheduleConflictException;
import com.josjis.mkb.exception.ZooException;
import com.josjis.mkb.repository.JadwalJagaRepository;
import com.josjis.mkb.repository.TukarShiftRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Jadwal jaga (zookeeper oleh Koordinator, dokter oleh Admin) dan tukar shift. */
@Service
@Transactional(rollbackFor = Exception.class)
public class PenjadwalanService {

    private final JadwalJagaRepository repo;
    private final TukarShiftRepository tukarRepo;
    private final StaffService staffService;
    private final AuditService audit;

    public PenjadwalanService(JadwalJagaRepository repo, TukarShiftRepository tukarRepo, StaffService staffService,
            AuditService audit) {
        this.repo = repo;
        this.tukarRepo = tukarRepo;
        this.staffService = staffService;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public JadwalJaga ambil(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Jadwal jaga " + id + " tidak ditemukan"));
    }

    /** Koordinator hanya boleh mengatur jadwal zookeeper; Admin hanya jadwal dokter. */
    private void periksaWewenang(Staff pelaku, Staff target) {
        boolean koordinatorUntukZookeeper = pelaku.getRole() == RoleStaff.KOORDINATOR_ZOOKEEPER && target.bisaSebagai(RoleStaff.ZOOKEEPER);
        boolean adminUntukDokter = pelaku.getRole() == RoleStaff.ADMIN && target.getRole() == RoleStaff.DOKTER_HEWAN;
        if (!koordinatorUntukZookeeper && !adminUntukDokter) {
            throw new ForbiddenException("Jadwal zookeeper disusun Koordinator, jadwal dokter disusun Admin");
        }
    }

    /** Validasi bentrok: staf yang sama tidak boleh punya dua jadwal pada tanggal dan shift yang sama. */
    public JadwalJaga susun(Long idPenyusun, Long idTarget, LocalDate tanggal, Shift shift) throws ZooException {
        Staff pelaku = staffService.ambil(idPenyusun);
        Staff target = staffService.ambil(idTarget);
        periksaWewenang(pelaku, target);
        if (!target.isAktif()) {
            throw new InvalidStateException("Akun " + target.getUsername() + " tidak aktif");
        }
        if (repo.existsByStaffIdAndTanggalAndShift(idTarget, tanggal, shift)) {
            throw new ScheduleConflictException(target.getNama() + " sudah punya jadwal " + shift + " pada " + tanggal);
        }
        JadwalJaga j = pelaku.getRole() == RoleStaff.ADMIN
                ? staffService.ambilSebagai(idPenyusun, Admin.class).susunJadwalDokter(target, tanggal, shift)
                : staffService.ambilSebagai(idPenyusun, KoordinatorZookeeper.class).susunJadwal(target, tanggal, shift);
        j = repo.save(j);
        audit.catat(idPenyusun, "SUSUN_JADWAL " + target.getUsername() + " " + tanggal + " " + shift, "JadwalJaga", j.getId());
        return j;
    }

    public void hapus(Long idJadwal, Long idPelaku) {
        JadwalJaga j = ambil(idJadwal);
        periksaWewenang(staffService.ambil(idPelaku), j.getStaff());
        repo.delete(j);
        audit.catat(idPelaku, "HAPUS_JADWAL " + j.getTanggal() + " " + j.getShift(), "JadwalJaga", idJadwal);
    }

    @Transactional(readOnly = true)
    public List<JadwalJaga> saya(Long idStaff) {
        return repo.findByStaffIdOrderByTanggalAscShiftAsc(idStaff);
    }

    @Transactional(readOnly = true)
    public List<JadwalJaga> rentang(LocalDate dari, LocalDate sampai) {
        return repo.findByTanggalBetweenOrderByTanggalAscShiftAsc(dari, sampai);
    }

    public TukarShift ajukanTukar(Long idJadwal, Long idPengaju) throws ZooException {
        JadwalJaga j = ambil(idJadwal);
        if (!j.getStaff().getId().equals(idPengaju)) {
            throw new ForbiddenException("Hanya pemilik jadwal yang boleh mengajukan tukar shift");
        }
        if (tukarRepo.existsByJadwalIdAndStatus(idJadwal, StatusTukarShift.DIAJUKAN)
                || tukarRepo.existsByJadwalIdAndStatus(idJadwal, StatusTukarShift.DISETUJUI)) {
            throw new InvalidStateException("Jadwal ini sudah punya pengajuan tukar shift yang aktif");
        }
        TukarShift t = tukarRepo.save(j.ajukanTukar(staffService.ambil(idPengaju)));
        audit.catat(idPengaju, "AJUKAN_TUKAR_SHIFT " + j.getTanggal() + " " + j.getShift(), "TukarShift", t.getId());
        return t;
    }

    @Transactional(readOnly = true)
    public List<TukarShift> daftarTukar(StatusTukarShift status) {
        return status == null ? tukarRepo.findAll() : tukarRepo.findByStatusOrderByIdAsc(status);
    }

    @Transactional(readOnly = true)
    public List<TukarShift> tukarSaya(Long idStaff) {
        return tukarRepo.findByPengajuIdOrderByIdDesc(idStaff);
    }

    public TukarShift putuskanTukar(Long idTukar, boolean setuju, Long idPenyetuju) throws ZooException {
        TukarShift t = tukarRepo.findById(idTukar).orElseThrow(() -> new ResourceNotFoundException("Pengajuan tukar shift " + idTukar + " tidak ditemukan"));
        Staff oleh = staffService.ambil(idPenyetuju);
        if (setuju) {
            t.setuju(oleh);
        } else {
            t.tolak(oleh);
        }
        audit.catat(idPenyetuju, (setuju ? "SETUJUI" : "TOLAK") + "_TUKAR_SHIFT", "TukarShift", idTukar);
        return t;
    }
}
