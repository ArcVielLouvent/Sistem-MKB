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
public class JenisTiketService {

    private final JenisTiketRepository repo;

    public JenisTiketService(JenisTiketRepository repo) {
        this.repo = repo;
    }

    public JenisTiket buat(TiketDto.JenisRequest req) {
        return repo.save(new JenisTiket(req.namaKategori(), req.hargaTiket(), req.keterangan()));
    }

    @Transactional(readOnly = true)
    public List<JenisTiket> daftar() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public JenisTiket ambil(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Jenis tiket " + id + " tidak ditemukan"));
    }

    public JenisTiket ubah(Long id, TiketDto.JenisRequest req) {
        JenisTiket j = ambil(id);
        j.ubah(req.namaKategori(), req.hargaTiket(), req.keterangan());
        return j;
    }

    public void hapus(Long id) {
        repo.delete(ambil(id));
        repo.flush();
    }
}
