package com.josjis.mkb.service;

import com.josjis.mkb.domain.ItemGudang;
import com.josjis.mkb.domain.LogStok;
import com.josjis.mkb.domain.Permintaan;
import com.josjis.mkb.domain.PermintaanObat;
import com.josjis.mkb.domain.PermintaanPakan;
import com.josjis.mkb.domain.StafGudang;
import com.josjis.mkb.domain.Staff;
import com.josjis.mkb.domain.enums.JenisItem;
import com.josjis.mkb.domain.enums.RoleStaff;
import com.josjis.mkb.domain.enums.StatusPermintaan;
import com.josjis.mkb.exception.ForbiddenException;
import com.josjis.mkb.exception.ResourceNotFoundException;
import com.josjis.mkb.exception.ZooException;
import com.josjis.mkb.repository.ItemGudangRepository;
import com.josjis.mkb.repository.LogStokRepository;
import com.josjis.mkb.repository.PermintaanRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Alur permintaan stok: ajukan -> setujui/tolak -> serahkan (stok keluar) -> terima -> (kembalikan sisa -> terima
 * pengembalian, stok masuk) -> selesai. Satu transaksi per langkah; gagal berarti rollback.
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class PermintaanService {

    public record BarisMinta(Long idItem, BigDecimal jumlah) {
    }

    private final PermintaanRepository repo;
    private final ItemGudangRepository itemRepo;
    private final LogStokRepository logRepo;
    private final StaffService staffService;
    private final AuditService audit;

    public PermintaanService(PermintaanRepository repo, ItemGudangRepository itemRepo, LogStokRepository logRepo,
            StaffService staffService, AuditService audit) {
        this.repo = repo;
        this.itemRepo = itemRepo;
        this.logRepo = logRepo;
        this.staffService = staffService;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public Permintaan ambil(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Permintaan " + id + " tidak ditemukan"));
    }

    @Transactional(readOnly = true)
    public List<Permintaan> daftar(StatusPermintaan status) {
        return status == null ? repo.findAllByOrderByIdDesc() : repo.findByStatusOrderByIdDesc(status);
    }

    @Transactional(readOnly = true)
    public List<Permintaan> saya(Long idStaff) {
        return repo.findByPemohonIdOrderByIdDesc(idStaff);
    }

    public Permintaan ajukan(JenisItem jenis, List<BarisMinta> baris, Long idPemohon) throws ZooException {
        Staff pemohon = staffService.ambil(idPemohon);
        RoleStaff syarat = jenis == JenisItem.PAKAN ? RoleStaff.ZOOKEEPER : RoleStaff.DOKTER_HEWAN;
        if (!pemohon.bisaSebagai(syarat)) {
            throw new ForbiddenException("Permintaan " + jenis + " hanya boleh diajukan oleh " + syarat);
        }
        Permintaan p = jenis == JenisItem.PAKAN ? new PermintaanPakan(pemohon) : new PermintaanObat(pemohon);
        for (BarisMinta b : baris) {
            ItemGudang item = itemRepo.findById(b.idItem()).orElseThrow(() -> new ResourceNotFoundException("Item gudang " + b.idItem() + " tidak ditemukan"));
            p.tambahItem(item, b.jumlah());
        }
        p.ajukan();
        p = repo.save(p);
        audit.catat(p);
        return p;
    }

    public Permintaan putuskan(Long id, boolean setuju, String alasan, Long idPenyetuju) throws ZooException {
        Permintaan p = ambil(id);
        Staff oleh = staffService.ambil(idPenyetuju);
        if (setuju) {
            p.setuju(oleh);
            audit.catat(idPenyetuju, "SETUJUI_PERMINTAAN_" + p.jenisBarang(), "Permintaan", id);
        } else {
            p.tolak(oleh, alasan);
            audit.catat(idPenyetuju, "TOLAK_PERMINTAAN_" + p.jenisBarang() + ": " + alasan, "Permintaan", id);
        }
        return p;
    }

    private void simpanLog(List<LogStok> logs) {
        for (LogStok l : logs) {
            audit.catat(logRepo.save(l));
        }
    }

    public Permintaan serahkan(Long id, Long idStaf) throws ZooException {
        Permintaan p = ambil(id);
        StafGudang sg = staffService.ambilSebagai(idStaf, StafGudang.class);
        simpanLog(sg.serahkan(p));
        audit.catat(idStaf, "SERAHKAN_BARANG_" + p.jenisBarang(), "Permintaan", id);
        return p;
    }

    public Permintaan terima(Long id, Long idPemohon) throws ZooException {
        Permintaan p = ambil(id);
        p.konfirmasiTerima(staffService.ambil(idPemohon));
        audit.catat(idPemohon, "TERIMA_BARANG_" + p.jenisBarang(), "Permintaan", id);
        return p;
    }

    public Permintaan kembalikan(Long id, Map<Long, BigDecimal> sisaPerItem, Long idPemohon) throws ZooException {
        Permintaan p = ambil(id);
        p.kembalikan(staffService.ambil(idPemohon), sisaPerItem);
        audit.catat(idPemohon, "KEMBALIKAN_SISA_" + p.jenisBarang(), "Permintaan", id);
        return p;
    }

    public Permintaan terimaKembali(Long id, Long idStaf) throws ZooException {
        Permintaan p = ambil(id);
        StafGudang sg = staffService.ambilSebagai(idStaf, StafGudang.class);
        simpanLog(sg.terimaKembali(p));
        audit.catat(idStaf, "TERIMA_PENGEMBALIAN_" + p.jenisBarang(), "Permintaan", id);
        return p;
    }

    public Permintaan selesai(Long id, Long idPemohon) throws ZooException {
        Permintaan p = ambil(id);
        p.selesai(staffService.ambil(idPemohon));
        audit.catat(idPemohon, "SELESAI_PERMINTAAN_" + p.jenisBarang(), "Permintaan", id);
        return p;
    }
}
