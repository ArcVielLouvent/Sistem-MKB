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
public class HewanService {

    private static final String STATUS_DEFAULT = "SEHAT";

    private final HewanRepository repo;
    private final KandangService kandangService;

    public HewanService(HewanRepository repo, KandangService kandangService) {
        this.repo = repo;
        this.kandangService = kandangService;
    }

    public Hewan buat(HewanDto.Request req) throws EnclosureFullException {
        Kandang k = kandangService.ambil(req.idKandang());
        String status = req.statusKesehatan() == null || req.statusKesehatan().isBlank()
                ? STATUS_DEFAULT : req.statusKesehatan();
        return repo.save(new Hewan(k, req.namaHewan(), req.spesies(), req.umur(), status));
    }

    @Transactional(readOnly = true)
    public List<Hewan> daftar(Long idKandang) {
        return idKandang == null ? repo.findAll() : repo.findByKandangIdOrderByIdAsc(idKandang);
    }

    @Transactional(readOnly = true)
    public Hewan ambil(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Hewan " + id + " tidak ditemukan"));
    }

    public Hewan ubah(Long id, HewanDto.Update req) {
        Hewan h = ambil(id);
        h.ubahData(req.namaHewan(), req.spesies(), req.umur());
        return h;
    }

    public Hewan updateStatus(Long id, String status) {
        Hewan h = ambil(id);
        h.updateStatus(status);
        return h;
    }

    public Hewan pindahKandang(Long id, Long idKandangTujuan) throws EnclosureFullException {
        Hewan h = ambil(id);
        h.pindahKandang(kandangService.ambil(idKandangTujuan));
        return h;
    }

    public void hapus(Long id) {
        repo.delete(ambil(id));
        repo.flush();
    }
}
