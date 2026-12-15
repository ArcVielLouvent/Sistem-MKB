package com.josjis.mkb.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** Satu baris barang dalam pengadaan. */
@Entity
@Table(name = "item_pengadaan")
@AttributeOverride(name = "id", column = @Column(name = "id_item_adaan"))
public class ItemPengadaan extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pengadaan", nullable = false)
    private Pengadaan pengadaan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_item", nullable = false)
    private ItemGudang item;

    @Column(name = "jumlah_diajukan", nullable = false, precision = 12, scale = 2)
    private BigDecimal jumlahDiajukan;

    @Column(name = "jumlah_diterima", nullable = false, precision = 12, scale = 2)
    private BigDecimal jumlahDiterima = BigDecimal.ZERO;

    protected ItemPengadaan() {
    }

    ItemPengadaan(Pengadaan pengadaan, ItemGudang item, BigDecimal jumlahDiajukan) {
        this.pengadaan = pengadaan;
        this.item = item;
        this.jumlahDiajukan = jumlahDiajukan;
    }

    void setJumlahDiterima(BigDecimal jumlah) {
        this.jumlahDiterima = jumlah;
    }

    public Pengadaan getPengadaan() { return pengadaan; }

    public ItemGudang getItem() { return item; }

    public BigDecimal getJumlahDiajukan() { return jumlahDiajukan; }

    public BigDecimal getJumlahDiterima() { return jumlahDiterima; }
}
