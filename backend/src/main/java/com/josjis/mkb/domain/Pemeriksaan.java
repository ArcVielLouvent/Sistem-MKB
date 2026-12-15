package com.josjis.mkb.domain;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** Rekam medis hasil pemeriksaan. */
@Entity
@DiscriminatorValue("PERIKSA")
public class Pemeriksaan extends RekamMedis {

    protected Pemeriksaan() {
    }

    Pemeriksaan(Hewan hewan, Staff dokter, JadwalPeriksa periksa, String diagnosis, String tindakan) {
        super(hewan, dokter, periksa, diagnosis, tindakan);
    }

    @Override
    public String ringkasan() {
        return "Pemeriksaan " + getHewan().getNamaHewan() + ": " + getDiagnosis() + " / " + getTindakan();
    }

    @Override
    public String getJenis() {
        return "PERIKSA";
    }
}
