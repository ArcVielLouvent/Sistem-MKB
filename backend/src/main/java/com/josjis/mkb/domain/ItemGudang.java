package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.JenisItem;
import com.josjis.mkb.exception.InsufficientStockException;
import com.josjis.mkb.exception.ZooException;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * ABSTRACT: barang gudang. Subclass ItemPakan dan ItemObat (SINGLE_TABLE, diskriminator "jenis").
 * Stok private; hanya berubah lewat tambahStok / kurangiStok / koreksiStok (ENCAPSULATION).
 */
@Entity
@Table(name = "item_gudang")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "jenis", discriminatorType = DiscriminatorType.STRING, length = 10)
@AttributeOverride(name = "id", column = @Column(name = "id_item"))
public abstract class ItemGudang extends BaseEntity {

    @Column(name = "nama_item", nullable = false, length = 100)
    private String namaItem;

    @Column(nullable = false, length = 20)
    private String satuan;

    @Column(name = "jumlah_stok", nullable = false, precision = 12, scale = 2)
    private BigDecimal jumlahStok = BigDecimal.ZERO;

    @Column(name = "ambang_minimum", nullable = false, precision = 12, scale = 2)
    private BigDecimal ambangMinimum = BigDecimal.ZERO;

    protected ItemGudang() {
    }

    protected ItemGudang(String namaItem, String satuan, BigDecimal stokAwal, BigDecimal ambangMinimum) {
        if (stokAwal == null || stokAwal.signum() < 0 || ambangMinimum == null || ambangMinimum.signum() < 0) {
            throw new IllegalArgumentException("Stok awal dan ambang minimum tidak boleh negatif");
        }
        this.namaItem = namaItem;
        this.satuan = satuan;
        this.jumlahStok = stokAwal;
        this.ambangMinimum = ambangMinimum;
    }

    /** Factory (POLYMORPHISM): membuat ItemPakan atau ItemObat. */
    public static ItemGudang buat(JenisItem jenis, String nama, String satuan, BigDecimal stokAwal,
            BigDecimal ambang, LocalDate kadaluarsa) {
        return switch (jenis) {
            case PAKAN -> new ItemPakan(nama, satuan, stokAwal, ambang);
            case OBAT -> new ItemObat(nama, satuan, stokAwal, ambang, kadaluarsa);
        };
    }

    public abstract JenisItem getJenis();

    /** Aturan pemakaian khusus jenis barang (ABSTRACT method, di-override subclass). */
    public abstract void validasiPemakaian() throws ZooException;

    public void ubahData(String namaBaru, String satuanBaru, BigDecimal ambangBaru) {
        if (ambangBaru == null || ambangBaru.signum() < 0) {
            throw new IllegalArgumentException("Ambang minimum tidak boleh negatif");
        }
        this.namaItem = namaBaru;
        this.satuan = satuanBaru;
        this.ambangMinimum = ambangBaru;
    }

    /** Tambah stok. */
    public void tambahStok(BigDecimal jumlah) {
        if (jumlah == null || jumlah.signum() <= 0) {
            throw new IllegalArgumentException("Jumlah tambah stok harus lebih dari 0");
        }
        this.jumlahStok = jumlahStok.add(jumlah);
    }

    /** OVERLOADING: tambah stok dengan alasan wajib (mis. hibah, temuan opname). */
    public void tambahStok(BigDecimal jumlah, String alasan) {
        if (alasan == null || alasan.isBlank()) {
            throw new IllegalArgumentException("Alasan penambahan stok wajib diisi");
        }
        tambahStok(jumlah);
    }

    /** Kurangi stok; tidak boleh minus. */
    public void kurangiStok(BigDecimal jumlah) throws InsufficientStockException {
        if (jumlah == null || jumlah.signum() <= 0) {
            throw new IllegalArgumentException("Jumlah kurang stok harus lebih dari 0");
        }
        if (jumlah.compareTo(jumlahStok) > 0) {
            throw new InsufficientStockException("Stok " + namaItem + " tidak cukup (tersisa " + jumlahStok + " "
                    + satuan + ", diminta " + jumlah + ")");
        }
        this.jumlahStok = jumlahStok.subtract(jumlah);
    }

    /** Menetapkan stok ke angka baru (hasil opname); mengembalikan selisih (baru - lama). */
    public BigDecimal koreksiStok(BigDecimal stokBaru) {
        if (stokBaru == null || stokBaru.signum() < 0) {
            throw new IllegalArgumentException("Stok baru tidak boleh negatif");
        }
        BigDecimal selisih = stokBaru.subtract(jumlahStok);
        this.jumlahStok = stokBaru;
        return selisih;
    }

    /** Stok sudah menyentuh atau di bawah ambang minimum. */
    public boolean stokMenipis() {
        return jumlahStok.compareTo(ambangMinimum) <= 0;
    }

    public String getNamaItem() { return namaItem; }

    public String getSatuan() { return satuan; }

    public BigDecimal getJumlahStok() { return jumlahStok; }

    public BigDecimal getAmbangMinimum() { return ambangMinimum; }

    public LocalDate getKadaluarsa() { return null; }
}
