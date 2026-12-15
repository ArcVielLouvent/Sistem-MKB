package com.josjis.mkb.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** Master spesies (kategori dan jenis pakan). */
@Entity
@Table(name = "spesies")
@AttributeOverride(name = "id", column = @Column(name = "id_spesies"))
public class Spesies extends BaseEntity {

    @Column(name = "nama_spesies", nullable = false, unique = true, length = 100)
    private String namaSpesies;

    @Column(nullable = false, length = 50)
    private String kategori;

    @Column(name = "jenis_pakan", nullable = false, length = 50)
    private String jenisPakan;

    protected Spesies() {
    }

    public Spesies(String namaSpesies, String kategori, String jenisPakan) {
        this.namaSpesies = namaSpesies;
        this.kategori = kategori;
        this.jenisPakan = jenisPakan;
    }

    public void ubah(String namaSpesies, String kategori, String jenisPakan) {
        this.namaSpesies = namaSpesies;
        this.kategori = kategori;
        this.jenisPakan = jenisPakan;
    }

    public String getNamaSpesies() { return namaSpesies; }

    public String getKategori() { return kategori; }

    public String getJenisPakan() { return jenisPakan; }
}
