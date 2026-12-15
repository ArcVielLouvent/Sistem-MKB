package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.JenisItem;
import com.josjis.mkb.exception.InvalidStateException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Obat: punya tanggal kedaluwarsa; obat kedaluwarsa tidak boleh dipakai. */
@Entity
@DiscriminatorValue("OBAT")
public class ItemObat extends ItemGudang {

    @Column(name = "kadaluarsa")
    private LocalDate kadaluarsa;

    protected ItemObat() {
    }

    ItemObat(String nama, String satuan, BigDecimal stokAwal, BigDecimal ambang, LocalDate kadaluarsa) {
        super(nama, satuan, stokAwal, ambang);
        this.kadaluarsa = kadaluarsa;
    }

    @Override
    public JenisItem getJenis() {
        return JenisItem.OBAT;
    }

    @Override
    public void validasiPemakaian() throws InvalidStateException {
        if (kadaluarsa != null && kadaluarsa.isBefore(LocalDate.now())) {
            throw new InvalidStateException("Obat " + getNamaItem() + " sudah kedaluwarsa (" + kadaluarsa + ")");
        }
    }

    public void ubahKadaluarsa(LocalDate baru) {
        this.kadaluarsa = baru;
    }

    @Override
    public LocalDate getKadaluarsa() { return kadaluarsa; }
}
