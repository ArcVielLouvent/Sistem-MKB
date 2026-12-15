package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.JenisItem;
import com.josjis.mkb.domain.enums.RoleStaff;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** Permintaan pakan oleh zookeeper; disetujui Koordinator Zookeeper. */
@Entity
@DiscriminatorValue("PAKAN")
public class PermintaanPakan extends Permintaan {

    protected PermintaanPakan() {
    }

    public PermintaanPakan(Staff pemohon) {
        super(pemohon);
    }

    @Override
    public JenisItem jenisBarang() {
        return JenisItem.PAKAN;
    }

    @Override
    public RoleStaff penyetuju() {
        return RoleStaff.KOORDINATOR_ZOOKEEPER;
    }
}
