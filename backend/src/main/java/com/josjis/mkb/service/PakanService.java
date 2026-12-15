package com.josjis.mkb.service;

import com.josjis.mkb.domain.Hewan;
import com.josjis.mkb.domain.ItemGudang;
import com.josjis.mkb.domain.KondisiHewan;
import com.josjis.mkb.domain.KoordinatorZookeeper;
import com.josjis.mkb.domain.TemplateMakan;
import com.josjis.mkb.domain.TugasMakan;
import com.josjis.mkb.domain.Zookeeper;
import com.josjis.mkb.domain.enums.RoleStaff;
import com.josjis.mkb.domain.enums.StatusTugas;
import com.josjis.mkb.exception.InvalidStateException;
import com.josjis.mkb.exception.ResourceNotFoundException;
import com.josjis.mkb.exception.ZooException;
import com.josjis.mkb.repository.HewanRepository;
import com.josjis.mkb.repository.ItemGudangRepository;
import com.josjis.mkb.repository.KondisiHewanRepository;
import com.josjis.mkb.repository.TemplateMakanRepository;
import com.josjis.mkb.repository.TugasMakanRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Template makan, pembuatan tugas harian (otomatis 00:00 atau manual), pencatatan pemberian pakan, laporan harian. */
@Service
@Transactional(rollbackFor = Exception.class)
public class PakanService {

    private final TemplateMakanRepository templateRepo;
    private final TugasMakanRepository tugasRepo;
    private final HewanRepository hewanRepo;
    private final ItemGudangRepository itemRepo;
    private final KondisiHewanRepository kondisiRepo;
    private final SpesiesService spesiesService;
    private final StaffService staffService;
    private final PenugasanService penugasanService;
    private final AuditService audit;

    public PakanService(TemplateMakanRepository templateRepo, TugasMakanRepository tugasRepo, HewanRepository hewanRepo,
            ItemGudangRepository itemRepo, KondisiHewanRepository kondisiRepo, SpesiesService spesiesService,
            StaffService staffService, PenugasanService penugasanService, AuditService audit) {
        this.templateRepo = templateRepo;
        this.tugasRepo = tugasRepo;
        this.hewanRepo = hewanRepo;
        this.itemRepo = itemRepo;
        this.kondisiRepo = kondisiRepo;
        this.spesiesService = spesiesService;
        this.staffService = staffService;
        this.penugasanService = penugasanService;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<TemplateMakan> daftarTemplate() {
        return templateRepo.findAllByOrderByIdAsc();
    }

    private TemplateMakan ambilTemplate(Long id) {
        return templateRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Template makan " + id + " tidak ditemukan"));
    }

    private ItemGudang ambilItem(Long id) {
        return itemRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Item gudang " + id + " tidak ditemukan"));
    }

    public TemplateMakan buatTemplate(Long idSpesies, Long idItem, LocalTime jam, BigDecimal takaran, Long idKoordinator) throws ZooException {
        KoordinatorZookeeper k = staffService.ambilSebagai(idKoordinator, KoordinatorZookeeper.class);
        TemplateMakan t = templateRepo.save(k.kelolaTemplate(spesiesService.ambil(idSpesies), ambilItem(idItem), jam, takaran));
        audit.catat(idKoordinator, "BUAT_TEMPLATE_MAKAN", "TemplateMakan", t.getId());
        return t;
    }

    public TemplateMakan ubahTemplate(Long id, Long idItem, LocalTime jam, BigDecimal takaran, Long idKoordinator) {
        TemplateMakan t = ambilTemplate(id);
        t.ubah(ambilItem(idItem), jam, takaran);
        audit.catat(idKoordinator, "UBAH_TEMPLATE_MAKAN", "TemplateMakan", id);
        return t;
    }

    public void hapusTemplate(Long id, Long idKoordinator) {
        templateRepo.delete(ambilTemplate(id));
        templateRepo.flush();
        audit.catat(idKoordinator, "HAPUS_TEMPLATE_MAKAN", "TemplateMakan", id);
    }

    /** Membuat tugas makan untuk tanggal tertentu dari semua template per hewan aktif (idempoten). Mengembalikan jumlah baru. */
    public int generateHarian(LocalDate tanggal, Long idPelaku) {
        int baru = 0;
        for (TemplateMakan t : templateRepo.findAllByOrderByIdAsc()) {
            for (Hewan h : hewanRepo.findBySpesiesIdAndAktifTrue(t.getSpesies().getId())) {
                if (!tugasRepo.existsByHewanIdAndTemplateIdAndTanggal(h.getId(), t.getId(), tanggal)) {
                    tugasRepo.save(t.buatTugasHarian(h, tanggal));
                    baru++;
                }
            }
        }
        audit.catat(idPelaku, "GENERATE_TUGAS_MAKAN " + tanggal + " (" + baru + " tugas)", "TugasMakan", null);
        return baru;
    }

    /** Koordinator melihat semua tugas; zookeeper hanya tugas pada spesies/kandang yang ditugaskan kepadanya. */
    @Transactional(readOnly = true)
    public List<TugasMakan> tugasHari(LocalDate tanggal, Long idStaff) {
        List<TugasMakan> semua = tugasRepo.findByTanggalOrderByIdAsc(tanggal);
        if (staffService.ambil(idStaff).getRole() != RoleStaff.ZOOKEEPER) {
            return semua;
        }
        return semua.stream().filter(t -> penugasanService.bertugasPada(idStaff, t.getHewan())).toList();
    }

    /** Alur: tugas harus TERJADWAL dan milik spesies/area zookeeper ini, kalau tidak 409. */
    public TugasMakan beri(Long idTugas, BigDecimal diberikan, BigDecimal sisa, Long idStaff) throws ZooException {
        TugasMakan t = tugasRepo.findById(idTugas).orElseThrow(() -> new ResourceNotFoundException("Tugas makan " + idTugas + " tidak ditemukan"));
        Zookeeper z = staffService.ambilSebagai(idStaff, Zookeeper.class);
        if (z.getRole() == RoleStaff.ZOOKEEPER && !penugasanService.bertugasPada(idStaff, t.getHewan())) {
            throw new InvalidStateException("Tugas makan ini bukan di spesies/area tugas Anda");
        }
        z.beriPakan(t, diberikan, sisa);
        audit.catat(idStaff, "BERI_PAKAN " + t.getHewan().getNamaHewan() + " " + diberikan, "TugasMakan", idTugas);
        return t;
    }

    /** Ringkasan harian untuk Koordinator. */
    @Transactional(readOnly = true)
    public Ringkasan laporanHarian(LocalDate tanggal) {
        List<TugasMakan> tugas = tugasRepo.findByTanggalOrderByIdAsc(tanggal);
        long selesai = tugas.stream().filter(t -> t.getStatus() == StatusTugas.SELESAI).count();
        BigDecimal diberikan = tugas.stream().map(TugasMakan::getJumlahDiberikan).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal sisa = tugas.stream().map(TugasMakan::getSisa).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new Ringkasan(tanggal, tugas.size(), selesai, tugas.size() - selesai, diberikan, sisa,
                kondisiRepo.findByTanggal(tanggal));
    }

    public record Ringkasan(LocalDate tanggal, long totalTugas, long selesai, long belumSelesai, BigDecimal totalDiberikan,
            BigDecimal totalSisa, List<KondisiHewan> kondisi) {
    }
}
