package com.josjis.mkb.service;

import com.josjis.mkb.domain.ItemGudang;
import com.josjis.mkb.domain.KepalaGudang;
import com.josjis.mkb.domain.LogStok;
import com.josjis.mkb.domain.Pengadaan;
import com.josjis.mkb.domain.StafGudang;
import com.josjis.mkb.domain.StokOpname;
import com.josjis.mkb.exception.ResourceNotFoundException;
import com.josjis.mkb.exception.ZooException;
import com.josjis.mkb.repository.ItemGudangRepository;
import com.josjis.mkb.repository.LogStokRepository;
import com.josjis.mkb.repository.PengadaanRepository;
import com.josjis.mkb.repository.StokOpnameRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Pengadaan barang dan stok opname (staf gudang menghitung, Kepala Gudang memeriksa dan mengoreksi). */
@Service
@Transactional(rollbackFor = Exception.class)
public class PengadaanService {

    public record BarisAdaan(Long idItem, BigDecimal jumlah) {
    }

    private final PengadaanRepository repo;
    private final StokOpnameRepository opnameRepo;
    private final ItemGudangRepository itemRepo;
    private final LogStokRepository logRepo;
    private final StaffService staffService;
    private final AuditService audit;

    public PengadaanService(PengadaanRepository repo, StokOpnameRepository opnameRepo, ItemGudangRepository itemRepo,
            LogStokRepository logRepo, StaffService staffService, AuditService audit) {
        this.repo = repo;
        this.opnameRepo = opnameRepo;
        this.itemRepo = itemRepo;
        this.logRepo = logRepo;
        this.staffService = staffService;
        this.audit = audit;
    }

    private ItemGudang item(Long id) {
        return itemRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Item gudang " + id + " tidak ditemukan"));
    }

    private void simpanLog(List<LogStok> logs) {
        for (LogStok l : logs) {
            audit.catat(logRepo.save(l));
        }
    }

    @Transactional(readOnly = true)
    public List<Pengadaan> daftar() {
        return repo.findAllByOrderByIdDesc();
    }

    @Transactional(readOnly = true)
    public Pengadaan ambil(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Pengadaan " + id + " tidak ditemukan"));
    }

    public Pengadaan ajukan(List<BarisAdaan> baris, Long idPengaju) throws ZooException {
        if (baris == null || baris.isEmpty()) {
            throw new IllegalArgumentException("Pengadaan harus berisi minimal satu barang");
        }
        Pengadaan p = new Pengadaan(staffService.ambilSebagai(idPengaju, StafGudang.class));
        for (BarisAdaan b : baris) {
            p.tambahItem(item(b.idItem()), b.jumlah());
        }
        p = repo.save(p);
        audit.catat(p);
        return p;
    }

    public Pengadaan putuskan(Long id, boolean setuju, Long idPenyetuju) throws ZooException {
        Pengadaan p = ambil(id);
        if (setuju) {
            p.setuju(staffService.ambil(idPenyetuju));
        } else {
            p.tolak(staffService.ambil(idPenyetuju));
        }
        audit.catat(idPenyetuju, (setuju ? "SETUJUI" : "TOLAK") + "_PENGADAAN", "Pengadaan", id);
        return p;
    }

    /** Catat penerimaan: stok bertambah dan mutasi MASUK dicatat (key = id barang; kosong = terima sesuai ajuan). */
    public Pengadaan terima(Long id, Map<Long, BigDecimal> diterima, Long idStaf) throws ZooException {
        Pengadaan p = ambil(id);
        StafGudang sg = staffService.ambilSebagai(idStaf, StafGudang.class);
        simpanLog(sg.catatPenerimaan(p, diterima == null ? Map.of() : diterima));
        audit.catat(idStaf, "TERIMA_PENGADAAN", "Pengadaan", id);
        return p;
    }

    @Transactional(readOnly = true)
    public List<StokOpname> daftarOpname() {
        return opnameRepo.findAllByOrderByIdDesc();
    }

    @Transactional(readOnly = true)
    public StokOpname ambilOpname(Long id) {
        return opnameRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Stok opname " + id + " tidak ditemukan"));
    }

    /** Staf gudang menghitung stok fisik; stok sistem disalin sebagai pembanding. */
    public StokOpname hitung(List<BarisAdaan> hitungan, Long idStaf) throws ZooException {
        if (hitungan == null || hitungan.isEmpty()) {
            throw new IllegalArgumentException("Opname harus berisi minimal satu barang");
        }
        StokOpname op = new StokOpname(staffService.ambilSebagai(idStaf, StafGudang.class));
        for (BarisAdaan b : hitungan) {
            op.tambahHitungan(item(b.idItem()), b.jumlah());
        }
        op = opnameRepo.save(op);
        audit.catat(idStaf, "STOK_OPNAME_DIHITUNG", "StokOpname", op.getId());
        return op;
    }

    /** Kepala Gudang memeriksa: tiap selisih wajib beralasan, stok dikoreksi, mutasi KOREKSI dicatat. */
    public StokOpname periksa(Long id, Map<Long, String> alasanPerItem, Long idKepala) throws ZooException {
        StokOpname op = ambilOpname(id);
        KepalaGudang kepala = staffService.ambilSebagai(idKepala, KepalaGudang.class);
        simpanLog(op.periksa(kepala, alasanPerItem == null ? Map.of() : alasanPerItem));
        audit.catat(idKepala, "STOK_OPNAME_DIPERIKSA", "StokOpname", id);
        return op;
    }
}
