package com.josjis.mkb.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * ABSTRACT: rekam medis hewan. Subclass Pemeriksaan dan Vaksinasi (SINGLE_TABLE, diskriminator "jenis").
 * Pemakaian obat adalah KOMPOSISI.
 */
@Entity
@Table(name = "rekam_medis")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "jenis", discriminatorType = DiscriminatorType.STRING, length = 10)
@AttributeOverride(name = "id", column = @Column(name = "id_rekam"))
public abstract class RekamMedis extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_hewan", nullable = false)
    private Hewan hewan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_dokter", nullable = false)
    private Staff dokter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_periksa")
    private JadwalPeriksa periksa;

    @Column(nullable = false)
    private LocalDate tanggal;

    @Column(nullable = false)
    private String diagnosis;

    @Column(nullable = false)
    private String tindakan;

    @OneToMany(mappedBy = "rekam", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PemakaianObat> pemakaianObat = new ArrayList<>();

    protected RekamMedis() {
    }

    protected RekamMedis(Hewan hewan, Staff dokter, JadwalPeriksa periksa, String diagnosis, String tindakan) {
        this.hewan = hewan;
        this.dokter = dokter;
        this.periksa = periksa;
        this.tanggal = LocalDate.now();
        this.diagnosis = diagnosis;
        this.tindakan = tindakan;
    }

    /** Ringkasan rekam untuk tampilan (ABSTRACT, di-override subclass). */
    public abstract String ringkasan();

    public abstract String getJenis();

    /** Mencatat pemakaian obat; obat kedaluwarsa atau barang non-obat ditolak. */
    public PemakaianObat catatObat(ItemGudang item, String dosis, BigDecimal jumlah) throws com.josjis.mkb.exception.ZooException {
        PemakaianObat p = new PemakaianObat(this, item, dosis, jumlah);
        pemakaianObat.add(p);
        return p;
    }

    public Hewan getHewan() { return hewan; }

    public Staff getDokter() { return dokter; }

    public JadwalPeriksa getPeriksa() { return periksa; }

    public LocalDate getTanggal() { return tanggal; }

    public String getDiagnosis() { return diagnosis; }

    public String getTindakan() { return tindakan; }

    public List<PemakaianObat> getPemakaianObat() { return pemakaianObat; }
}
