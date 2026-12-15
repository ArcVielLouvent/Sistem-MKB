package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.KondisiKebersihan;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

/** Catatan kebersihan kandang oleh staf. */
@Entity
@Table(name = "kebersihan_kandang")
@AttributeOverride(name = "id", column = @Column(name = "id_kebersihan"))
public class KebersihanKandang extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_kandang", nullable = false)
    private Kandang kandang;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_staff", nullable = false)
    private Staff staff;

    @Column(nullable = false)
    private Instant waktu;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private KondisiKebersihan kondisi;

    protected KebersihanKandang() {
    }

    KebersihanKandang(Kandang kandang, Staff staff, KondisiKebersihan kondisi) {
        this.kandang = kandang;
        this.staff = staff;
        this.kondisi = kondisi;
        this.waktu = Instant.now();
    }

    public Kandang getKandang() { return kandang; }

    public Staff getStaff() { return staff; }

    public Instant getWaktu() { return waktu; }

    public KondisiKebersihan getKondisi() { return kondisi; }
}
