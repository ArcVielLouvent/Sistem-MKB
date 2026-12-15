package com.josjis.mkb.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

/** Catatan perpindahan hewan antar kandang. */
@Entity
@Table(name = "riwayat_pindah")
@AttributeOverride(name = "id", column = @Column(name = "id_pindah"))
public class RiwayatPindah extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_hewan", nullable = false)
    private Hewan hewan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_kandang_asal", nullable = false)
    private Kandang kandangAsal;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_kandang_tujuan", nullable = false)
    private Kandang kandangTujuan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_staff", nullable = false)
    private Staff staff;

    @Column(nullable = false)
    private Instant waktu;

    @Column(nullable = false)
    private String alasan;

    protected RiwayatPindah() {
    }

    public RiwayatPindah(Hewan hewan, Kandang asal, Kandang tujuan, Staff staff, String alasan) {
        this.hewan = hewan;
        this.kandangAsal = asal;
        this.kandangTujuan = tujuan;
        this.staff = staff;
        this.alasan = (alasan == null || alasan.isBlank()) ? "-" : alasan;
        this.waktu = Instant.now();
    }

    public Hewan getHewan() { return hewan; }

    public Kandang getKandangAsal() { return kandangAsal; }

    public Kandang getKandangTujuan() { return kandangTujuan; }

    public Staff getStaff() { return staff; }

    public Instant getWaktu() { return waktu; }

    public String getAlasan() { return alasan; }
}
