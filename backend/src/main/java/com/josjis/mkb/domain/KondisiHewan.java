package com.josjis.mkb.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

/** Kondisi harian hewan (nafsu makan, perilaku). */
@Entity
@Table(name = "kondisi_hewan")
@AttributeOverride(name = "id", column = @Column(name = "id_kondisi"))
public class KondisiHewan extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_hewan", nullable = false)
    private Hewan hewan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_staff", nullable = false)
    private Staff staff;

    @Column(nullable = false)
    private LocalDate tanggal;

    @Column(name = "nafsu_makan", nullable = false, length = 50)
    private String nafsuMakan;

    @Column(nullable = false)
    private String perilaku;

    protected KondisiHewan() {
    }

    KondisiHewan(Hewan hewan, Staff staff, LocalDate tanggal, String nafsuMakan, String perilaku) {
        this.hewan = hewan;
        this.staff = staff;
        this.tanggal = tanggal;
        this.nafsuMakan = nafsuMakan;
        this.perilaku = perilaku;
    }

    public Hewan getHewan() { return hewan; }

    public Staff getStaff() { return staff; }

    public LocalDate getTanggal() { return tanggal; }

    public String getNafsuMakan() { return nafsuMakan; }

    public String getPerilaku() { return perilaku; }
}
