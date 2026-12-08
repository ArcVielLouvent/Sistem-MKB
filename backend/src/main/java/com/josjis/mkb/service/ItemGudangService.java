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

/** Master gudang + mutasi stok manual. Setiap perubahan stok dicatat di LogStokGudang. */
@Service
@Transactional(rollbackFor = Exception.class)
public class ItemGudangService {

    private final ItemGudangRepository repo;
    private final LogStokGudangRepository logRepo;
    private final StaffService staffService;

    public ItemGudangService(ItemGudangRepository repo, LogStokGudangRepository logRepo, StaffService staffService) {
        this.repo = repo;
        this.logRepo = logRepo;
        this.staffService = staffService;
    }

    public ItemGudang buat(ItemGudangDto.Request req, Long idStaff) {
        ItemGudang item = repo.save(new ItemGudang(req.namaItem(), req.jenisItem(), req.jumlahStok(), req.satuan()));
        if (req.jumlahStok() > 0) {
            catat(item, staffService.ambil(idStaff), TipeMutasi.MASUK, req.jumlahStok());
        }
        return item;
    }

    @Transactional(readOnly = true)
    public List<ItemGudang> daftar(JenisItem jenis) {
        return jenis == null ? repo.findAll() : repo.findByJenisItemOrderByNamaItemAsc(jenis);
    }

    @Transactional(readOnly = true)
    public ItemGudang ambil(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Item gudang " + id + " tidak ditemukan"));
    }

    public ItemGudang ubah(Long id, ItemGudangDto.Update req) {
        ItemGudang item = ambil(id);
        item.ubahData(req.namaItem(), req.satuan());
        return item;
    }

    public ItemGudang stokMasuk(Long id, int jumlah, Long idStaff) {
        ItemGudang item = ambil(id);
        item.tambahStok(jumlah);
        catat(item, staffService.ambil(idStaff), TipeMutasi.MASUK, jumlah);
        return item;
    }

    public ItemGudang stokKeluar(Long id, int jumlah, Long idStaff) throws InsufficientStockException {
        ItemGudang item = ambil(id);
        item.kurangiStok(jumlah);
        catat(item, staffService.ambil(idStaff), TipeMutasi.KELUAR, jumlah);
        return item;
    }

    /** Dipakai juga oleh modul pakan dan rekam medis untuk mencatat mutasi keluar. */
    public void catat(ItemGudang item, Staff staff, TipeMutasi tipe, int jumlah) {
        LogStokGudang log = new LogStokGudang(item, staff, tipe, jumlah, LocalDate.now());
        log.catatLog();
        logRepo.save(log);
    }

    @Transactional(readOnly = true)
    public List<LogStokGudang> log(Long idItem) {
        ambil(idItem);
        return logRepo.findByItemIdOrderByIdDesc(idItem);
    }

    public void hapus(Long id) {
        repo.delete(ambil(id));
        repo.flush();
    }
}
