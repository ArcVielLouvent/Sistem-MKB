package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.JenisItem;
import com.josjis.mkb.exception.InvalidItemTypeException;
import com.josjis.mkb.exception.ZooException;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** Obat yang dipakai pada satu rekam medis (obat didapat lewat permintaan obat, jadi stok tidak dipotong lagi). */
@Entity
@Table(name = "pemakaian_obat")
@AttributeOverride(name = "id", column = @Column(name = "id_pemakaian"))
public class PemakaianObat extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_rekam", nullable = false)
    private RekamMedis rekam;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_item", nullable = false)
    private ItemGudang item;

    @Column(nullable = false, length = 100)
    private String dosis;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal jumlah;

    protected PemakaianObat() {
    }

    PemakaianObat(RekamMedis rekam, ItemGudang item, String dosis, BigDecimal jumlah) throws ZooException {
        if (item.getJenis() != JenisItem.OBAT) {
            throw new InvalidItemTypeException("Barang " + item.getNamaItem() + " bukan obat");
        }
        if (jumlah == null || jumlah.signum() <= 0) {
            throw new IllegalArgumentException("Jumlah obat harus lebih dari 0");
        }
        item.validasiPemakaian();
        this.rekam = rekam;
        this.item = item;
        this.dosis = dosis;
        this.jumlah = jumlah;
    }

    public RekamMedis getRekam() { return rekam; }

    public ItemGudang getItem() { return item; }

    public String getDosis() { return dosis; }

    public BigDecimal getJumlah() { return jumlah; }
}
