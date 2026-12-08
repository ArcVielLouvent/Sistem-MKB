package com.josjis.mkb.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Riwayat pemeriksaan hewan. Penggunaan obat adalah KOMPOSISI: hanya ada sebagai bagian rekam medis. */
@Entity
@Table(name = "rekam_medis")
@AttributeOverride(name = "id", column = @Column(name = "id_rekam_medis"))
public class RekamMedis extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_hewan", nullable = false)
    private Hewan hewan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_staff", nullable = false)
    private Staff staff;

    @Column(name = "tanggal_periksa", nullable = false)
    private LocalDate tanggalPeriksa;

    @Column(nullable = false, length = 255)
    private String diagnosis;

    @Column(nullable = false, length = 255)
    private String tindakan;

    @OneToMany(mappedBy = "rekamMedis", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PenggunaanObat> daftarObat = new ArrayList<>();

    protected RekamMedis() {
    }

    public RekamMedis(Hewan hewan, Staff staff, LocalDate tanggalPeriksa, String diagnosis, String tindakan) {
        this.hewan = hewan;
        this.staff = staff;
        this.tanggalPeriksa = tanggalPeriksa;
        this.diagnosis = diagnosis;
        this.tindakan = tindakan;
    }

    /** tambahRekam(): mendaftarkan rekam medis ini ke riwayat hewan. */
    public void tambahRekam() {
        hewan.getRekamMedis().add(this);
    }

    public Hewan getHewan() { return hewan; }

    public Staff getStaff() { return staff; }

    public LocalDate getTanggalPeriksa() { return tanggalPeriksa; }

    public String getDiagnosis() { return diagnosis; }

    public String getTindakan() { return tindakan; }

    public List<PenggunaanObat> getDaftarObat() { return daftarObat; }
}
