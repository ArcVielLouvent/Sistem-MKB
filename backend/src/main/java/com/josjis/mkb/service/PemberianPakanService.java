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
public class PemberianPakanService {

    private final PemberianPakanRepository repo;
    private final HewanService hewanService;
    private final ItemGudangService itemService;
    private final StaffService staffService;

    public PemberianPakanService(PemberianPakanRepository repo, HewanService hewanService,
            ItemGudangService itemService, StaffService staffService) {
        this.repo = repo;
        this.hewanService = hewanService;
        this.itemService = itemService;
        this.staffService = staffService;
    }

    /** Membuat jadwal pakan: staff harus Zookeeper dan item harus berjenis PAKAN. */
    public PemberianPakan jadwalkan(PemberianPakanDto.Request req)
            throws InvalidStaffRoleException, InvalidItemTypeException {
        Staff zookeeper = staffService.wajibPeran(req.idStaff(), RoleStaff.ZOOKEEPER);
        Hewan hewan = hewanService.ambil(req.idHewan());
        ItemGudang item = itemService.ambil(req.idItem());
        if (item.getJenisItem() != JenisItem.PAKAN) {
            throw new InvalidItemTypeException("Item " + item.getNamaItem() + " bukan pakan");
        }
        return repo.save(new PemberianPakan(hewan, item, zookeeper, req.waktuPakan(), req.jumlahPakan()));
    }

    /** Menyelesaikan pemberian pakan: stok berkurang dan mutasi KELUAR dicatat atas nama pemberi. */
    public PemberianPakan selesaikan(Long id, Long idStaffPemberi)
            throws InvalidStateException, InsufficientStockException {
        PemberianPakan p = ambil(id);
        Staff pemberi = staffService.ambil(idStaffPemberi);
        p.catatPemberian();
        itemService.catat(p.getItem(), pemberi, TipeMutasi.KELUAR, p.getJumlahPakan());
        return p;
    }

    public PemberianPakan batalkan(Long id) throws InvalidStateException {
        PemberianPakan p = ambil(id);
        p.batalkan();
        return p;
    }

    @Transactional(readOnly = true)
    public List<PemberianPakan> daftar(StatusPakan status, Long idHewan) {
        if (status != null) {
            return repo.findByStatusOrderByWaktuPakanAsc(status);
        }
        if (idHewan != null) {
            return repo.findByHewanIdOrderByWaktuPakanDesc(idHewan);
        }
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public PemberianPakan ambil(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Pemberian pakan " + id + " tidak ditemukan"));
    }
}
