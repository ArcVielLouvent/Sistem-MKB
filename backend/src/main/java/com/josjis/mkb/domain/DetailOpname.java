package com.josjis.mkb.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** Satu baris hitungan opname: stok sistem vs stok fisik. */
@Entity
@Table(name = "detail_opname")
@AttributeOverride(name = "id", column = @Column(name = "id_detail"))
public class DetailOpname extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_opname", nullable = false)
    private StokOpname opname;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_item", nullable = false)
    private ItemGudang item;

    @Column(name = "stok_sistem", nullable = false, precision = 12, scale = 2)
    private BigDecimal stokSistem;

    @Column(name = "stok_fisik", nullable = false, precision = 12, scale = 2)
    private BigDecimal stokFisik;

    @Column(name = "alasan_koreksi")
    private String alasanKoreksi;

    protected DetailOpname() {
    }

    DetailOpname(StokOpname opname, ItemGudang item, BigDecimal stokSistem, BigDecimal stokFisik) {
        this.opname = opname;
        this.item = item;
        this.stokSistem = stokSistem;
        this.stokFisik = stokFisik;
    }

    /** Selisih fisik dikurangi sistem (negatif = barang hilang/berkurang). */
    public BigDecimal selisih() {
        return stokFisik.subtract(stokSistem);
    }

    void setAlasanKoreksi(String alasan) {
        this.alasanKoreksi = alasan;
    }

    public StokOpname getOpname() { return opname; }

    public ItemGudang getItem() { return item; }

    public BigDecimal getStokSistem() { return stokSistem; }

    public BigDecimal getStokFisik() { return stokFisik; }

    public String getAlasanKoreksi() { return alasanKoreksi; }
}
