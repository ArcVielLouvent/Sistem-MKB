package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.JenisItem;
import com.josjis.mkb.exception.InsufficientStockException;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

/** Master barang gudang (pakan dan obat). Log stok adalah KOMPOSISI: melekat pada satu barang. */
@Entity
@Table(name = "item_gudang")
@AttributeOverride(name = "id", column = @Column(name = "id_item"))
public class ItemGudang extends BaseEntity {

    @Column(name = "nama_item", nullable = false, length = 100)
    private String namaItem;

    @Enumerated(EnumType.STRING)
    @Column(name = "jenis_item", nullable = false, length = 10)
    private JenisItem jenisItem;

    @Column(name = "jumlah_stok", nullable = false)
    private int jumlahStok;

    @Column(nullable = false, length = 20)
    private String satuan;

    @OneToMany(mappedBy = "item", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LogStokGudang> logStok = new ArrayList<>();

    protected ItemGudang() {
    }

    public ItemGudang(String namaItem, JenisItem jenisItem, int jumlahStok, String satuan) {
        if (jumlahStok < 0) {
            throw new IllegalArgumentException("Stok awal tidak boleh negatif");
        }
        this.namaItem = namaItem;
        this.jenisItem = jenisItem;
        this.jumlahStok = jumlahStok;
        this.satuan = satuan;
    }

    public void ubahData(String namaBaru, String satuanBaru) {
        this.namaItem = namaBaru;
        this.satuan = satuanBaru;
    }

    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah tambah stok harus lebih dari 0");
        }
        this.jumlahStok += jumlah;
    }

    public void kurangiStok(int jumlah) throws InsufficientStockException {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah kurang stok harus lebih dari 0");
        }
        if (jumlah > jumlahStok) {
            throw new InsufficientStockException("Stok " + namaItem + " tidak cukup (tersisa " + jumlahStok
                    + " " + satuan + ", diminta " + jumlah + ")");
        }
        this.jumlahStok -= jumlah;
    }

    public String getNamaItem() { return namaItem; }

    public JenisItem getJenisItem() { return jenisItem; }

    public int getJumlahStok() { return jumlahStok; }

    public String getSatuan() { return satuan; }

    public List<LogStokGudang> getLogStok() { return logStok; }
}
