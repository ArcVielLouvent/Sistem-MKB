package com.josjis.mkb.service;

import com.josjis.mkb.domain.Hewan;
import com.josjis.mkb.domain.Kandang;
import com.josjis.mkb.domain.PenugasanArea;
import com.josjis.mkb.domain.Spesies;
import com.josjis.mkb.domain.Staff;
import com.josjis.mkb.domain.enums.RoleStaff;
import com.josjis.mkb.exception.InvalidStaffRoleException;
import com.josjis.mkb.exception.ResourceNotFoundException;
import com.josjis.mkb.repository.PenugasanAreaRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Penugasan zookeeper ke spesies/kandang (diatur Koordinator). Dipakai untuk memeriksa hak memberi pakan. */
@Service
@Transactional(rollbackFor = Exception.class)
public class PenugasanService {

    private final PenugasanAreaRepository repo;
    private final StaffService staffService;
    private final SpesiesService spesiesService;
    private final KandangService kandangService;
    private final AuditService audit;

    public PenugasanService(PenugasanAreaRepository repo, StaffService staffService, SpesiesService spesiesService,
            KandangService kandangService, AuditService audit) {
        this.repo = repo;
        this.staffService = staffService;
        this.spesiesService = spesiesService;
        this.kandangService = kandangService;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<PenugasanArea> daftar() {
        return repo.findAllByOrderByIdAsc();
    }

    public PenugasanArea buat(Long idStaff, Long idSpesies, Long idKandang, Long idPelaku) throws InvalidStaffRoleException {
        Staff target = staffService.ambil(idStaff);
        if (!target.bisaSebagai(RoleStaff.ZOOKEEPER)) {
            throw new InvalidStaffRoleException("Penugasan area hanya untuk zookeeper");
        }
        Spesies sp = idSpesies == null ? null : spesiesService.ambil(idSpesies);
        Kandang kd = idKandang == null ? null : kandangService.ambil(idKandang);
        PenugasanArea p = repo.save(new PenugasanArea(target, sp, kd));
        audit.catat(idPelaku, "ATUR_PENUGASAN " + target.getUsername(), "PenugasanArea", p.getId());
        return p;
    }

    public void hapus(Long id, Long idPelaku) {
        PenugasanArea p = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Penugasan " + id + " tidak ditemukan"));
        repo.delete(p);
        audit.catat(idPelaku, "HAPUS_PENUGASAN", "PenugasanArea", id);
    }

    /** Apakah zookeeper ini bertugas pada hewan tersebut (spesies atau kandangnya masuk penugasan). */
    @Transactional(readOnly = true)
    public boolean bertugasPada(Long idStaff, Hewan hewan) {
        return repo.findByStaffId(idStaff).stream().anyMatch(p -> p.mencakup(hewan));
    }

    @Transactional(readOnly = true)
    public List<PenugasanArea> milik(Long idStaff) {
        return repo.findByStaffId(idStaff);
    }
}
