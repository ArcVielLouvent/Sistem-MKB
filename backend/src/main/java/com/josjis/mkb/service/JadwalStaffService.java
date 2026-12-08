package com.josjis.mkb.service;

import com.josjis.mkb.domain.*;
import com.josjis.mkb.domain.enums.*;
import com.josjis.mkb.dto.*;
import com.josjis.mkb.exception.*;
import com.josjis.mkb.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(rollbackFor = Exception.class)
public class JadwalStaffService {

    private final JadwalStaffRepository repo;
    private final StaffService staffService;
    private final KandangService kandangService;

    public JadwalStaffService(JadwalStaffRepository repo, StaffService staffService, KandangService kandangService) {
        this.repo = repo;
        this.staffService = staffService;
        this.kandangService = kandangService;
    }

    /** Jadwal jaga kandang hanya untuk Zookeeper; satu staff tidak boleh ganda di tanggal+shift yang sama. */
    public JadwalStaff buat(JadwalStaffDto.Request req) throws InvalidStaffRoleException, InvalidStateException {
        Staff staff = staffService.wajibPeran(req.idStaff(), RoleStaff.ZOOKEEPER);
        Kandang kandang = kandangService.ambil(req.idKandang());
        if (repo.existsByStaffIdAndTanggalAndShift(staff.getId(), req.tanggal(), req.shift())) {
            throw new InvalidStateException("Staff sudah punya jadwal pada tanggal dan shift tersebut");
        }
        return repo.save(JadwalStaff.buatJadwal(staff, kandang, req.tanggal(), req.shift()));
    }

    @Transactional(readOnly = true)
    public List<JadwalStaff> daftar(LocalDate tanggal, Long idStaff) {
        if (tanggal != null) {
            return repo.findByTanggalOrderByShiftAscIdAsc(tanggal);
        }
        if (idStaff != null) {
            return repo.findByStaffIdOrderByTanggalDescIdDesc(idStaff);
        }
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public JadwalStaff ambil(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Jadwal " + id + " tidak ditemukan"));
    }

    /** ubahJadwal(): staff tetap, kandang/tanggal/shift boleh diganti. */
    public JadwalStaff ubah(Long id, JadwalStaffDto.Request req) throws InvalidStateException {
        JadwalStaff j = ambil(id);
        boolean berubah = !j.getTanggal().equals(req.tanggal()) || j.getShift() != req.shift();
        if (berubah && repo.existsByStaffIdAndTanggalAndShift(j.getStaff().getId(), req.tanggal(), req.shift())) {
            throw new InvalidStateException("Staff sudah punya jadwal pada tanggal dan shift tersebut");
        }
        j.ubahJadwal(kandangService.ambil(req.idKandang()), req.tanggal(), req.shift());
        return j;
    }

    public void hapus(Long id) {
        repo.delete(ambil(id));
        repo.flush();
    }
}
