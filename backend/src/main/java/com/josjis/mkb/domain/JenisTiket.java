package com.josjis.mkb.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** Master kategori tiket beserta tarif resminya. */
@Entity
@Table(name = "jenis_tiket")
@AttributeOverride(name = "id", column = @Column(name = "id_jenis_tiket"))
public class JenisTiket extends BaseEntity {

    @Column(name = "nama_kategori", nullable = false, length = 50)
    private String namaKategori;

    @Column(name = "harga_tiket", nullable = false, precision = 12, scale = 2)
    private BigDecimal hargaTiket;

    @Column(length = 255)
    private String keterangan;

    protected JenisTiket() {
    }

    public JenisTiket(String namaKategori, BigDecimal hargaTiket, String keterangan) {
        ubah(namaKategori, hargaTiket, keterangan);
    }

    public void ubah(String namaBaru, BigDecimal hargaBaru, String keteranganBaru) {
        if (hargaBaru == null || hargaBaru.signum() < 0) {
            throw new IllegalArgumentException("Harga tiket tidak boleh negatif");
        }
        this.namaKategori = namaBaru;
        this.hargaTiket = hargaBaru;
        this.keterangan = keteranganBaru;
    }

    /** hitungHarga(): harga satu tiket. */
    public BigDecimal hitungHarga() {
        return hargaTiket;
    }

    /** Total harga untuk sejumlah tiket. */
    public BigDecimal hitungHarga(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah tiket harus lebih dari 0");
        }
        return hargaTiket.multiply(BigDecimal.valueOf(jumlah));
    }

    public String getNamaKategori() { return namaKategori; }

    public BigDecimal getHargaTiket() { return hargaTiket; }

    public String getKeterangan() { return keterangan; }
}
