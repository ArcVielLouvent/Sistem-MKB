package com.josjis.mkb.service;

import com.josjis.mkb.domain.Kandang;
import com.josjis.mkb.domain.KebersihanKandang;
import com.josjis.mkb.domain.enums.KondisiKebersihan;
import com.josjis.mkb.domain.enums.TipeKandang;
import com.josjis.mkb.exception.EnclosureFullException;
import com.josjis.mkb.exception.InvalidStateException;
import com.josjis.mkb.exception.ResourceNotFoundException;
import com.josjis.mkb.repository.KandangRepository;
import com.josjis.mkb.repository.KebersihanKandangRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Kandang dan peruntukan spesies (Koordinator), serta pencatatan kebersihan (Zookeeper). */
@Service
@Transactional(rollbackFor = Exception.class)
public class KandangService {

    private final KandangRepository repo;
    private final KebersihanKandangRepository kebersihanRepo;
    private final SpesiesService spesiesService;
    private final StaffService staffService;
    private final AuditService audit;

    public KandangService(KandangRepository repo, KebersihanKandangRepository kebersihanRepo, SpesiesService spesiesService,
            StaffService staffService, AuditService audit) {
        this.repo = repo;
        this.kebersihanRepo = kebersihanRepo;
        this.spesiesService = spesiesService;
        this.staffService = staffService;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<Kandang> daftar() {
        return repo.findAllByOrderByKodeAsc();
    }

    @Transactional(readOnly = true)
    public Kandang ambil(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Kandang " + id + " tidak ditemukan"));
    }

    public Kandang buat(String kode, String zona, int kapasitas, TipeKandang tipe, Long idSpesies, Long idStaff)
            throws InvalidStateException {
        if (repo.existsByKode(kode)) {
            throw new InvalidStateException("Kode kandang '" + kode + "' sudah dipakai");
        }
        Kandang k = repo.save(new Kandang(kode, zona, kapasitas, tipe, spesiesService.ambil(idSpesies)));
        audit.catat(idStaff, "BUAT_KANDANG " + kode, "Kandang", k.getId());
        return k;
    }

    /** Mengubah data/peruntukan; kapasitas baru tidak boleh di bawah jumlah hewan yang menghuni, spesies tidak boleh diganti bila berisi. */
    public Kandang ubah(Long id, String zona, int kapasitas, TipeKandang tipe, Long idSpesies, Long idStaff)
            throws InvalidStateException, EnclosureFullException {
        Kandang k = ambil(id);
        int huni = k.getKapasitasMaks() - k.cekKapasitas();
        if (kapasitas < huni) {
            throw new EnclosureFullException("Kapasitas baru " + kapasitas + " lebih kecil dari jumlah hewan penghuni (" + huni + ")");
        }
        if (huni > 0 && !k.getSpesies().getId().equals(idSpesies)) {
            throw new InvalidStateException("Spesies peruntukan tidak bisa diganti selama kandang masih berisi hewan");
        }
        k.ubah(zona, kapasitas, tipe, spesiesService.ambil(idSpesies));
        audit.catat(idStaff, "UBAH_KANDANG " + k.getKode(), "Kandang", id);
        return k;
    }

    public void hapus(Long id, Long idStaff) throws InvalidStateException {
        Kandang k = ambil(id);
        if (k.getKapasitasMaks() != k.cekKapasitas()) {
            throw new InvalidStateException("Kandang masih berisi hewan");
        }
        repo.delete(k);
        repo.flush();
        audit.catat(idStaff, "HAPUS_KANDANG " + k.getKode(), "Kandang", id);
    }

    public KebersihanKandang catatKebersihan(Long idKandang, KondisiKebersihan kondisi, Long idStaff) {
        Kandang k = ambil(idKandang);
        KebersihanKandang kb = k.catatKebersihan(staffService.ambil(idStaff), kondisi);
        kb = kebersihanRepo.save(kb);
        audit.catat(idStaff, "CATAT_KEBERSIHAN " + k.getKode() + " " + kondisi, "Kandang", idKandang);
        return kb;
    }

    @Transactional(readOnly = true)
    public List<KebersihanKandang> riwayatKebersihan(Long idKandang) {
        ambil(idKandang);
        return kebersihanRepo.findByKandangIdOrderByWaktuDesc(idKandang);
    }
}
