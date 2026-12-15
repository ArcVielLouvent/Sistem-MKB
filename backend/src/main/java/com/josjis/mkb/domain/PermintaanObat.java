package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.JenisItem;
import com.josjis.mkb.domain.enums.RoleStaff;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** Permintaan obat oleh dokter hewan; disetujui Kepala Gudang. */
@Entity
@DiscriminatorValue("OBAT")
public class PermintaanObat extends Permintaan {

    protected PermintaanObat() {
    }

    public PermintaanObat(Staff pemohon) {
        super(pemohon);
    }

    @Override
    public JenisItem jenisBarang() {
        return JenisItem.OBAT;
    }

    @Override
    public RoleStaff penyetuju() {
        return RoleStaff.KEPALA_GUDANG;
    }
}
