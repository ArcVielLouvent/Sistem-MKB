package com.josjis.mkb.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Penugasan zookeeper ke spesies dan/atau kandang tertentu (minimal salah satu terisi). */
@Entity
@Table(name = "penugasan_area")
@AttributeOverride(name = "id", column = @Column(name = "id_penugasan"))
public class PenugasanArea extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_staff", nullable = false)
    private Staff staff;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_spesies")
    private Spesies spesies;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_kandang")
    private Kandang kandang;

    protected PenugasanArea() {
    }

    public PenugasanArea(Staff staff, Spesies spesies, Kandang kandang) {
        if (spesies == null && kandang == null) {
            throw new IllegalArgumentException("Penugasan butuh spesies atau kandang");
        }
        this.staff = staff;
        this.spesies = spesies;
        this.kandang = kandang;
    }

    /** Apakah hewan ini masuk wilayah tugas (spesies atau kandangnya cocok). */
    public boolean mencakup(Hewan h) {
        boolean spesiesCocok = spesies != null && spesies.getId().equals(h.getSpesies().getId());
        boolean kandangCocok = kandang != null && kandang.getId().equals(h.getKandang().getId());
        return spesiesCocok || kandangCocok;
    }

    public Staff getStaff() { return staff; }

    public Spesies getSpesies() { return spesies; }

    public Kandang getKandang() { return kandang; }
}
