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
public class KandangService {

    private final KandangRepository repo;

    public KandangService(KandangRepository repo) {
        this.repo = repo;
    }

    public Kandang buat(String zona, int kapasitas, String kebersihan) {
        return repo.save(new Kandang(zona, kapasitas, kebersihan));
    }

    @Transactional(readOnly = true)
    public List<Kandang> daftar() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public Kandang ambil(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Kandang " + id + " tidak ditemukan"));
    }

    public Kandang ubah(Long id, String zona, int kapasitas, String kebersihan) throws InvalidStateException {
        Kandang k = ambil(id);
        if (kapasitas < k.getDaftarHewan().size()) {
            throw new InvalidStateException("Kapasitas baru (" + kapasitas + ") lebih kecil dari jumlah hewan saat ini ("
                    + k.getDaftarHewan().size() + ")");
        }
        k.ubah(zona, kapasitas, kebersihan);
        return k;
    }

    public Kandang updateKebersihan(Long id, String status) {
        Kandang k = ambil(id);
        k.updateKebersihan(status);
        return k;
    }

    public void hapus(Long id) {
        repo.delete(ambil(id));
        repo.flush();
    }
}
