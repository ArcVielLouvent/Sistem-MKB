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
public class RekamMedisService {

    private final RekamMedisRepository repo;
    private final HewanService hewanService;
    private final ItemGudangService itemService;
    private final StaffService staffService;

    public RekamMedisService(RekamMedisRepository repo, HewanService hewanService, ItemGudangService itemService,
            StaffService staffService) {
        this.repo = repo;
        this.hewanService = hewanService;
        this.itemService = itemService;
        this.staffService = staffService;
    }

    /**
     * Mencatat pemeriksaan oleh dokter (dari token). Obat yang diresepkan memotong stok; bila stok kurang,
     * seluruh transaksi dibatalkan (rollback).
     */
    public RekamMedis catat(RekamMedisDto.Request req, Long idDokter)
            throws InvalidStaffRoleException, InvalidItemTypeException, InsufficientStockException {
        Staff dokter = staffService.wajibPeran(idDokter, RoleStaff.DOKTER_HEWAN);
        Hewan hewan = hewanService.ambil(req.idHewan());
        LocalDate tanggal = req.tanggalPeriksa() != null ? req.tanggalPeriksa() : LocalDate.now();

        RekamMedis rm = new RekamMedis(hewan, dokter, tanggal, req.diagnosis(), req.tindakan());
        rm.tambahRekam();

        if (req.obat() != null) {
            for (RekamMedisDto.ObatRequest o : req.obat()) {
                ItemGudang item = itemService.ambil(o.idItem());
                PenggunaanObat po = new PenggunaanObat(rm, item, o.dosis(), o.jumlahObat());
                po.catatObat();
                itemService.catat(item, dokter, TipeMutasi.KELUAR, o.jumlahObat());
            }
        }
        if (req.statusKesehatanBaru() != null && !req.statusKesehatanBaru().isBlank()) {
            hewan.updateStatus(req.statusKesehatanBaru());
        }
        return repo.saveAndFlush(rm);
    }

    @Transactional(readOnly = true)
    public List<RekamMedis> daftar(Long idHewan) {
        return idHewan == null ? repo.findAll() : repo.findByHewanIdOrderByTanggalPeriksaDescIdDesc(idHewan);
    }

    @Transactional(readOnly = true)
    public RekamMedis ambil(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Rekam medis " + id + " tidak ditemukan"));
    }
}
