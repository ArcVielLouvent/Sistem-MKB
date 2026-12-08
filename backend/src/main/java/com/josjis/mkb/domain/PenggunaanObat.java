package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.JenisItem;
import com.josjis.mkb.exception.InsufficientStockException;
import com.josjis.mkb.exception.InvalidItemTypeException;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Obat yang diresepkan dalam satu rekam medis. Mencatatnya mengurangi stok gudang. */
@Entity
@Table(name = "penggunaan_obat")
@AttributeOverride(name = "id", column = @Column(name = "id_penggunaan"))
public class PenggunaanObat extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_rekam_medis", nullable = false)
    private RekamMedis rekamMedis;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_item", nullable = false)
    private ItemGudang item;

    @Column(nullable = false, length = 100)
    private String dosis;

    @Column(name = "jumlah_obat", nullable = false)
    private int jumlahObat;

    protected PenggunaanObat() {
    }

    public PenggunaanObat(RekamMedis rekamMedis, ItemGudang item, String dosis, int jumlahObat) {
        if (jumlahObat <= 0) {
            throw new IllegalArgumentException("Jumlah obat harus lebih dari 0");
        }
        this.rekamMedis = rekamMedis;
        this.item = item;
        this.dosis = dosis;
        this.jumlahObat = jumlahObat;
    }

    /** catatObat(): memastikan item adalah obat, memotong stok, lalu menempel ke rekam medis. */
    public void catatObat() throws InvalidItemTypeException, InsufficientStockException {
        if (item.getJenisItem() != JenisItem.OBAT) {
            throw new InvalidItemTypeException("Item " + item.getNamaItem() + " bukan obat");
        }
        item.kurangiStok(jumlahObat);
        rekamMedis.getDaftarObat().add(this);
    }

    public RekamMedis getRekamMedis() { return rekamMedis; }

    public ItemGudang getItem() { return item; }

    public String getDosis() { return dosis; }

    public int getJumlahObat() { return jumlahObat; }
}
