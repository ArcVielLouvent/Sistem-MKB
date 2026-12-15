package com.josjis.mkb.service;

import com.josjis.mkb.domain.DokterHewan;
import com.josjis.mkb.domain.Hewan;
import com.josjis.mkb.domain.Kandang;
import com.josjis.mkb.domain.KondisiHewan;
import com.josjis.mkb.domain.RiwayatPindah;
import com.josjis.mkb.domain.Staff;
import com.josjis.mkb.domain.Zookeeper;
import com.josjis.mkb.domain.enums.RoleStaff;
import com.josjis.mkb.domain.enums.StatusKesehatan;
import com.josjis.mkb.exception.ForbiddenException;
import com.josjis.mkb.exception.ResourceNotFoundException;
import com.josjis.mkb.exception.ZooException;
import com.josjis.mkb.repository.HewanRepository;
import com.josjis.mkb.repository.KondisiHewanRepository;
import com.josjis.mkb.repository.RiwayatPindahRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Hewan: daftar, ubah, pindah kandang (termasuk karantina), status kesehatan, kondisi harian. */
@Service
@Transactional(rollbackFor = Exception.class)
public class HewanService {

    private final HewanRepository repo;
    private final RiwayatPindahRepository riwayatRepo;
    private final KondisiHewanRepository kondisiRepo;
    private final SpesiesService spesiesService;
    private final KandangService kandangService;
    private final StaffService staffService;
    private final AuditService audit;

    public HewanService(HewanRepository repo, RiwayatPindahRepository riwayatRepo, KondisiHewanRepository kondisiRepo,
            SpesiesService spesiesService, KandangService kandangService, StaffService staffService, AuditService audit) {
        this.repo = repo;
        this.riwayatRepo = riwayatRepo;
        this.kondisiRepo = kondisiRepo;
        this.spesiesService = spesiesService;
        this.kandangService = kandangService;
        this.staffService = staffService;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<Hewan> daftar() {
        return repo.findAllByOrderByNamaHewanAsc();
    }

    @Transactional(readOnly = true)
    public Hewan ambil(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Hewan " + id + " tidak ditemukan"));
    }

    /** Mendaftarkan hewan: cek kecocokan spesies dan kapasitas kandang. */
    public Hewan daftarkan(Long idSpesies, Long idKandang, String nama, int umur, Long idStaff) throws ZooException {
        Hewan h = new Hewan(spesiesService.ambil(idSpesies), kandangService.ambil(idKandang), nama, umur);
        h = repo.save(h);
        audit.catat(idStaff, "DAFTAR_HEWAN " + nama, "Hewan", h.getId());
        return h;
    }

    public Hewan ubah(Long id, String nama, int umur, Long idStaff) {
        Hewan h = ambil(id);
        h.ubahData(nama, umur);
        audit.catat(idStaff, "UBAH_HEWAN " + nama, "Hewan", id);
        return h;
    }

    public void nonaktifkan(Long id, Long idStaff) {
        Hewan h = ambil(id);
        h.nonaktifkan();
        audit.catat(idStaff, "NONAKTIFKAN_HEWAN " + h.getNamaHewan(), "Hewan", id);
    }

    /**
     * Memindahkan hewan. Zookeeper boleh ke kandang mana pun yang cocok; dokter hanya ke kandang karantina
     * untuk hewan dalam spesialisasinya. Spesies harus sama dengan peruntukan kandang, dan kapasitas harus tersedia.
     */
    public RiwayatPindah pindah(Long idHewan, Long idKandangTujuan, String alasan, Long idStaff) throws ZooException {
        Hewan h = ambil(idHewan);
        Kandang tujuan = kandangService.ambil(idKandangTujuan);
        Staff pelaku = staffService.ambil(idStaff);
        RiwayatPindah r;
        if (pelaku.getRole() == RoleStaff.DOKTER_HEWAN) {
            DokterHewan dokter = staffService.ambilSebagai(idStaff, DokterHewan.class);
            if (!tujuan.isKarantina()) {
                throw new ForbiddenException("Dokter hanya boleh memindahkan hewan ke kandang karantina");
            }
            dokter.pastikanMenangani(h);
            Kandang asal = h.pindahKandang(tujuan);
            r = new RiwayatPindah(h, asal, tujuan, dokter, alasan == null || alasan.isBlank() ? "Karantina" : alasan);
        } else {
            Zookeeper z = staffService.ambilSebagai(idStaff, Zookeeper.class);
            r = z.pindahHewan(h, tujuan, alasan);
        }
        r = riwayatRepo.save(r);
        audit.catat(idStaff, "PINDAH_HEWAN " + h.getNamaHewan() + " -> " + tujuan.getKode(), "Hewan", idHewan);
        return r;
    }

    /** Memperbarui status kesehatan (dokter, dalam spesialisasinya). */
    public Hewan ubahStatus(Long idHewan, StatusKesehatan status, Long idDokter) throws ZooException {
        Hewan h = ambil(idHewan);
        staffService.ambilSebagai(idDokter, DokterHewan.class).pastikanMenangani(h);
        h.updateStatus(status);
        audit.catat(idDokter, "UBAH_STATUS_KESEHATAN " + h.getNamaHewan() + " " + status, "Hewan", idHewan);
        return h;
    }

    @Transactional(readOnly = true)
    public List<RiwayatPindah> riwayatPindah(Long idHewan) {
        ambil(idHewan);
        return riwayatRepo.findByHewanIdOrderByWaktuDesc(idHewan);
    }

    public KondisiHewan catatKondisi(Long idHewan, LocalDate tanggal, String nafsu, String perilaku, Long idStaff) {
        Hewan h = ambil(idHewan);
        KondisiHewan k = kondisiRepo.save(h.catatKondisi(staffService.ambil(idStaff), tanggal == null ? LocalDate.now() : tanggal, nafsu, perilaku));
        audit.catat(idStaff, "CATAT_KONDISI " + h.getNamaHewan(), "Hewan", idHewan);
        return k;
    }

    @Transactional(readOnly = true)
    public List<KondisiHewan> kondisi(Long idHewan) {
        ambil(idHewan);
        return kondisiRepo.findByHewanIdOrderByTanggalDesc(idHewan);
    }
}
