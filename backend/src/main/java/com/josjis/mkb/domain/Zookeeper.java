package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.RoleStaff;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.util.Set;

/** Mengelola kandang & hewan, mengatur jadwal pakan dan memberi pakan. */
@Entity
@DiscriminatorValue("ZOOKEEPER")
public class Zookeeper extends Staff {

    protected Zookeeper() {
    }

    Zookeeper(String nama, String username, String passwordHash) {
        super(nama, username, passwordHash);
    }

    @Override
    public RoleStaff getRole() {
        return RoleStaff.ZOOKEEPER;
    }

    @Override
    public Set<String> getHakAkses() {
        return Set.of("kelolaKandang", "kelolaHewan", "jadwalPakan", "beriPakan");
    }
}
