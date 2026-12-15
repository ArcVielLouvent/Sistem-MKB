package com.josjis.mkb.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** Satu baris barang dalam permintaan (jumlah diminta, diserahkan, dikembalikan). */
@Entity
@Table(name = "item_permintaan")
@AttributeOverride(name = "id", column = @Column(name = "id_item_minta"))
public class ItemPermintaan extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_permintaan", nullable = false)
    private Permintaan permintaan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_item", nullable = false)
    private ItemGudang item;

    @Column(name = "jumlah_diminta", nullable = false, precision = 12, scale = 2)
    private BigDecimal jumlahDiminta;

    @Column(name = "jumlah_diserahkan", nullable = false, precision = 12, scale = 2)
    private BigDecimal jumlahDiserahkan = BigDecimal.ZERO;

    @Column(name = "jumlah_dikembalikan", nullable = false, precision = 12, scale = 2)
    private BigDecimal jumlahDikembalikan = BigDecimal.ZERO;

    protected ItemPermintaan() {
    }

    ItemPermintaan(Permintaan permintaan, ItemGudang item, BigDecimal jumlahDiminta) {
        this.permintaan = permintaan;
        this.item = item;
        this.jumlahDiminta = jumlahDiminta;
    }

    void setJumlahDiserahkan(BigDecimal jumlah) {
        this.jumlahDiserahkan = jumlah;
    }

    void setJumlahDikembalikan(BigDecimal jumlah) {
        this.jumlahDikembalikan = jumlah;
    }

    public Permintaan getPermintaan() { return permintaan; }

    public ItemGudang getItem() { return item; }

    public BigDecimal getJumlahDiminta() { return jumlahDiminta; }

    public BigDecimal getJumlahDiserahkan() { return jumlahDiserahkan; }

    public BigDecimal getJumlahDikembalikan() { return jumlahDikembalikan; }
}
