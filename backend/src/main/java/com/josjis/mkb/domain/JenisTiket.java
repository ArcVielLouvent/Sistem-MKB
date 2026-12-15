package com.josjis.mkb.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** Kategori tiket beserta tarifnya. */
@Entity
@Table(name = "jenis_tiket")
@AttributeOverride(name = "id", column = @Column(name = "id_jenis_tiket"))
public class JenisTiket extends BaseEntity {

    @Column(name = "nama_kategori", nullable = false, length = 100)
    private String namaKategori;

    @Column(name = "harga_tiket", nullable = false, precision = 12, scale = 2)
    private BigDecimal hargaTiket;

    @Column(nullable = false)
    private boolean aktif = true;

    protected JenisTiket() {
    }

    public JenisTiket(String namaKategori, BigDecimal hargaTiket) {
        periksaHarga(hargaTiket);
        this.namaKategori = namaKategori;
        this.hargaTiket = hargaTiket;
    }

    private static void periksaHarga(BigDecimal harga) {
        if (harga == null || harga.signum() < 0) {
            throw new IllegalArgumentException("Harga tiket tidak boleh negatif");
        }
    }

    public void ubah(String namaKategori, BigDecimal hargaTiket, boolean aktif) {
        periksaHarga(hargaTiket);
        this.namaKategori = namaKategori;
        this.hargaTiket = hargaTiket;
        this.aktif = aktif;
    }

    /** Harga satu tiket. */
    public BigDecimal hitungHarga() {
        return hargaTiket;
    }

    /** OVERLOADING: harga untuk sejumlah tiket. */
    public BigDecimal hitungHarga(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah tiket harus lebih dari 0");
        }
        return hargaTiket.multiply(BigDecimal.valueOf(jumlah));
    }

    public String getNamaKategori() { return namaKategori; }

    public BigDecimal getHargaTiket() { return hargaTiket; }

    public boolean isAktif() { return aktif; }
}
