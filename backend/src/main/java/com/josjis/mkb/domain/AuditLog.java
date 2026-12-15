package com.josjis.mkb.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

/** Jejak audit: siapa (staff, kosong bila dijalankan sistem), melakukan apa, pada entitas apa, kapan. */
@Entity
@Table(name = "audit_log")
@AttributeOverride(name = "id", column = @Column(name = "id_audit"))
public class AuditLog extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_staff")
    private Staff staff;

    @Column(nullable = false)
    private String aksi;

    @Column(nullable = false, length = 50)
    private String entitas;

    @Column(name = "id_entitas")
    private Long idEntitas;

    @Column(nullable = false)
    private Instant waktu;

    protected AuditLog() {
    }

    public AuditLog(Staff staff, String aksi, String entitas, Long idEntitas) {
        this.staff = staff;
        this.aksi = aksi.length() > 250 ? aksi.substring(0, 250) : aksi;
        this.entitas = entitas;
        this.idEntitas = idEntitas;
        this.waktu = Instant.now();
    }

    public Staff getStaff() { return staff; }

    public String getAksi() { return aksi; }

    public String getEntitas() { return entitas; }

    public Long getIdEntitas() { return idEntitas; }

    public Instant getWaktu() { return waktu; }
}
