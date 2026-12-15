package com.josjis.mkb.service;

import com.josjis.mkb.domain.Spesies;
import com.josjis.mkb.exception.InvalidStateException;
import com.josjis.mkb.exception.ResourceNotFoundException;
import com.josjis.mkb.repository.SpesiesRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Master spesies (dikelola Admin). */
@Service
@Transactional(rollbackFor = Exception.class)
public class SpesiesService {

    private final SpesiesRepository repo;
    private final AuditService audit;

    public SpesiesService(SpesiesRepository repo, AuditService audit) {
        this.repo = repo;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<Spesies> daftar() {
        return repo.findAllByOrderByNamaSpesiesAsc();
    }

    @Transactional(readOnly = true)
    public Spesies ambil(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Spesies " + id + " tidak ditemukan"));
    }

    public Spesies buat(String nama, String kategori, String jenisPakan, Long idStaff) throws InvalidStateException {
        if (repo.existsByNamaSpesies(nama)) {
            throw new InvalidStateException("Spesies '" + nama + "' sudah ada");
        }
        Spesies s = repo.save(new Spesies(nama, kategori, jenisPakan));
        audit.catat(idStaff, "BUAT_SPESIES " + nama, "Spesies", s.getId());
        return s;
    }

    public Spesies ubah(Long id, String nama, String kategori, String jenisPakan, Long idStaff) {
        Spesies s = ambil(id);
        s.ubah(nama, kategori, jenisPakan);
        audit.catat(idStaff, "UBAH_SPESIES " + nama, "Spesies", id);
        return s;
    }

    public void hapus(Long id, Long idStaff) {
        Spesies s = ambil(id);
        repo.delete(s);
        repo.flush();
        audit.catat(idStaff, "HAPUS_SPESIES " + s.getNamaSpesies(), "Spesies", id);
    }
}
