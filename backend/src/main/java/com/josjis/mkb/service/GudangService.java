package com.josjis.mkb.service;

import com.josjis.mkb.domain.ItemGudang;
import com.josjis.mkb.domain.LogStok;
import com.josjis.mkb.domain.Staff;
import com.josjis.mkb.domain.enums.JenisItem;
import com.josjis.mkb.domain.enums.SumberMutasi;
import com.josjis.mkb.domain.enums.TipeMutasi;
import com.josjis.mkb.exception.ResourceNotFoundException;
import com.josjis.mkb.repository.ItemGudangRepository;
import com.josjis.mkb.repository.LogStokRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Master item gudang, daftar stok, stok menipis, dan log mutasi. */
@Service
@Transactional(rollbackFor = Exception.class)
public class GudangService {

    private final ItemGudangRepository repo;
    private final LogStokRepository logRepo;
    private final StaffService staffService;
    private final AuditService audit;

    public GudangService(ItemGudangRepository repo, LogStokRepository logRepo, StaffService staffService, AuditService audit) {
        this.repo = repo;
        this.logRepo = logRepo;
        this.staffService = staffService;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<ItemGudang> daftar(JenisItem jenis) {
        List<ItemGudang> semua = repo.findAllByOrderByNamaItemAsc();
        return jenis == null ? semua : semua.stream().filter(i -> i.getJenis() == jenis).toList();
    }

    @Transactional(readOnly = true)
    public List<ItemGudang> menipis() {
        return repo.findMenipis();
    }

    @Transactional(readOnly = true)
    public ItemGudang ambil(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Item gudang " + id + " tidak ditemukan"));
    }

    /** Stok awal > 0 dicatat sebagai mutasi MASUK (sumber MANUAL). */
    public ItemGudang buat(JenisItem jenis, String nama, String satuan, BigDecimal stokAwal, BigDecimal ambang, LocalDate kadaluarsa, Long idStaff) {
        ItemGudang item = repo.save(ItemGudang.buat(jenis, nama, satuan, stokAwal, ambang, kadaluarsa));
        if (stokAwal.signum() > 0) {
            Staff s = staffService.ambil(idStaff);
            LogStok log = logRepo.save(new LogStok(item, s, null, null, TipeMutasi.MASUK, SumberMutasi.MANUAL, stokAwal));
            audit.catat(log);
        }
        audit.catat(idStaff, "BUAT_ITEM " + nama, "ItemGudang", item.getId());
        return item;
    }

    public ItemGudang ubah(Long id, String nama, String satuan, BigDecimal ambang, LocalDate kadaluarsa, Long idStaff) {
        ItemGudang item = ambil(id);
        item.ubahData(nama, satuan, ambang);
        if (item instanceof com.josjis.mkb.domain.ItemObat obat) {
            obat.ubahKadaluarsa(kadaluarsa);
        }
        audit.catat(idStaff, "UBAH_ITEM " + nama, "ItemGudang", id);
        return item;
    }

    public void hapus(Long id, Long idStaff) {
        ItemGudang item = ambil(id);
        repo.delete(item);
        repo.flush();
        audit.catat(idStaff, "HAPUS_ITEM " + item.getNamaItem(), "ItemGudang", id);
    }

    @Transactional(readOnly = true)
    public List<LogStok> log(Long idItem) {
        if (idItem == null) {
            return logRepo.findAllByOrderByIdDesc();
        }
        ambil(idItem);
        return logRepo.findByItemIdOrderByIdDesc(idItem);
    }
}
