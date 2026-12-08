package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.RoleStaff;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.util.Set;

/** Mengelola stok pakan & obat serta mencatat mutasi stok. */
@Entity
@DiscriminatorValue("STAFF_GUDANG")
public class StaffGudang extends Staff {

    protected StaffGudang() {
    }

    StaffGudang(String nama, String username, String passwordHash) {
        super(nama, username, passwordHash);
    }

    @Override
    public RoleStaff getRole() {
        return RoleStaff.STAFF_GUDANG;
    }

    @Override
    public Set<String> getHakAkses() {
        return Set.of("kelolaStok", "catatMutasi");
    }
}
