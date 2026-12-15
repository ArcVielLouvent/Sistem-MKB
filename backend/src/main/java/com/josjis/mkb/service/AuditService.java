package com.josjis.mkb.service;

import com.josjis.mkb.domain.AuditLog;
import com.josjis.mkb.domain.Staff;
import com.josjis.mkb.domain.kontrak.Diaudit;
import com.josjis.mkb.repository.AuditLogRepository;
import com.josjis.mkb.repository.StaffRepository;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Menulis jejak audit dalam transaksi yang sama dengan perubahan datanya (commit data + audit log). */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class AuditService {

    private final AuditLogRepository repo;
    private final StaffRepository staffRepo;

    public AuditService(AuditLogRepository repo, StaffRepository staffRepo) {
        this.repo = repo;
        this.staffRepo = staffRepo;
    }

    /** idStaff boleh null untuk tindakan sistem (job terjadwal). */
    public void catat(Long idStaff, String aksi, String entitas, Long idEntitas) {
        Staff s = idStaff == null ? null : staffRepo.getReferenceById(idStaff);
        repo.save(new AuditLog(s, aksi, entitas, idEntitas));
    }

    /** Untuk objek yang tahu cara membuat audit log-nya sendiri (kontrak Diaudit). */
    public void catat(Diaudit objek) {
        repo.save(objek.keAuditLog());
    }

    @Transactional(readOnly = true)
    public List<AuditLog> terbaru(int limit) {
        return repo.findAllByOrderByIdDesc(PageRequest.of(0, Math.max(1, Math.min(limit, 500))));
    }
}
