package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.RoleStaff;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.util.Set;

/** Mengelola staff, mencatat pengunjung & tiket, melihat laporan keuangan dan operasional. */
@Entity
@DiscriminatorValue("ADMIN")
public class Admin extends Staff {

    protected Admin() {
    }

    Admin(String nama, String username, String passwordHash) {
        super(nama, username, passwordHash);
    }

    @Override
    public RoleStaff getRole() {
        return RoleStaff.ADMIN;
    }

    @Override
    public Set<String> getHakAkses() {
        return Set.of("kelolaStaff", "catatTiket", "lihatLaporan");
    }
}
