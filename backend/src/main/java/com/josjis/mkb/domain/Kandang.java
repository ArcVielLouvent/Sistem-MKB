package com.josjis.mkb.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

/** Kandang menampung hewan (AGREGASI: hewan tetap ada bila dipindah ke kandang lain). */
@Entity
@Table(name = "kandang")
@AttributeOverride(name = "id", column = @Column(name = "id_kandang"))
public class Kandang extends BaseEntity {

    @Column(nullable = false, length = 50)
    private String zona;

    @Column(name = "kapasitas_maks", nullable = false)
    private int kapasitasMaks;

    @Column(name = "status_kebersihan", nullable = false, length = 30)
    private String statusKebersihan;

    @OneToMany(mappedBy = "kandang")
    private List<Hewan> daftarHewan = new ArrayList<>();

    protected Kandang() {
    }

    public Kandang(String zona, int kapasitasMaks, String statusKebersihan) {
        ubah(zona, kapasitasMaks, statusKebersihan);
    }

    public void ubah(String zonaBaru, int kapasitasBaru, String kebersihanBaru) {
        if (kapasitasBaru <= 0) {
            throw new IllegalArgumentException("Kapasitas maksimum harus lebih dari 0");
        }
        this.zona = zonaBaru;
        this.kapasitasMaks = kapasitasBaru;
        this.statusKebersihan = kebersihanBaru;
    }

    /** Sisa kapasitas (kapasitas maksimum dikurangi jumlah hewan saat ini). */
    public int cekKapasitas() {
        return kapasitasMaks - daftarHewan.size();
    }

    public void updateKebersihan(String statusBaru) {
        this.statusKebersihan = statusBaru;
    }

    public String getZona() { return zona; }

    public int getKapasitasMaks() { return kapasitasMaks; }

    public String getStatusKebersihan() { return statusKebersihan; }

    public List<Hewan> getDaftarHewan() { return daftarHewan; }
}
