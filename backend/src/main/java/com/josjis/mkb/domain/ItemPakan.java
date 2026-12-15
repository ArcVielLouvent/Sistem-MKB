package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.JenisItem;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;

/** Barang pakan hewan. */
@Entity
@DiscriminatorValue("PAKAN")
public class ItemPakan extends ItemGudang {

    protected ItemPakan() {
    }

    ItemPakan(String nama, String satuan, BigDecimal stokAwal, BigDecimal ambang) {
        super(nama, satuan, stokAwal, ambang);
    }

    @Override
    public JenisItem getJenis() {
        return JenisItem.PAKAN;
    }

    /** Pakan tidak punya syarat khusus selain stok (dicek saat kurangiStok). */
    @Override
    public void validasiPemakaian() {
        // sengaja kosong
    }
}
