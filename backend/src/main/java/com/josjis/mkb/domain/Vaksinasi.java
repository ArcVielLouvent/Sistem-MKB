package com.josjis.mkb.domain;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** Rekam medis vaksinasi (menyimpan nama vaksin). */
@Entity
@DiscriminatorValue("VAKSIN")
public class Vaksinasi extends RekamMedis {

    @Column(name = "nama_vaksin", length = 100)
    private String namaVaksin;

    protected Vaksinasi() {
    }

    Vaksinasi(Hewan hewan, Staff dokter, JadwalPeriksa periksa, String diagnosis, String tindakan, String namaVaksin) {
        super(hewan, dokter, periksa, diagnosis, tindakan);
        if (namaVaksin == null || namaVaksin.isBlank()) {
            throw new IllegalArgumentException("Nama vaksin wajib diisi");
        }
        this.namaVaksin = namaVaksin;
    }

    @Override
    public String ringkasan() {
        return "Vaksinasi " + namaVaksin + " untuk " + getHewan().getNamaHewan();
    }

    @Override
    public String getJenis() {
        return "VAKSIN";
    }

    public String getNamaVaksin() { return namaVaksin; }
}
