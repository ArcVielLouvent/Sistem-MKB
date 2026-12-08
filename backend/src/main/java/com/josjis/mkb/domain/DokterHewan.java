package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.RoleStaff;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.util.Set;

/** Mengelola status hewan, mencatat rekam medis dan penggunaan obat. */
@Entity
@DiscriminatorValue("DOKTER_HEWAN")
public class DokterHewan extends Staff {

    protected DokterHewan() {
    }

    DokterHewan(String nama, String username, String passwordHash) {
        super(nama, username, passwordHash);
    }

    @Override
    public RoleStaff getRole() {
        return RoleStaff.DOKTER_HEWAN;
    }

    @Override
    public Set<String> getHakAkses() {
        return Set.of("kelolaHewan", "catatRekamMedis", "catatObat");
    }
}
