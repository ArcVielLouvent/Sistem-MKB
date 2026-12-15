package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.RoleStaff;
import com.josjis.mkb.domain.enums.Shift;
import com.josjis.mkb.exception.InvalidStaffRoleException;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

/** Zookeeper dengan wewenang tambahan: susun jadwal, kelola template makan, setujui permintaan pakan (EXTENDS Zookeeper). */
@Entity
@DiscriminatorValue("KOORDINATOR_ZOOKEEPER")
public class KoordinatorZookeeper extends Zookeeper {

    protected KoordinatorZookeeper() {
    }

    KoordinatorZookeeper(String nama, String username, String passwordHash) {
        super(nama, username, passwordHash);
    }

    @Override
    public RoleStaff getRole() {
        return RoleStaff.KOORDINATOR_ZOOKEEPER;
    }

    /** OVERRIDING + pewarisan: hak akses Zookeeper ditambah hak koordinator. */
    @Override
    public Set<String> getHakAkses() {
        Set<String> hak = new HashSet<>(super.getHakAkses());
        hak.addAll(Set.of("kelolaKandang", "aturPenugasanArea", "susunJadwalZookeeper", "setujuiTukarShift",
                "kelolaTemplateMakan", "setujuiPermintaanPakan", "tinjauLaporanHarian"));
        return hak;
    }

    /** Menyusun jadwal jaga untuk seorang zookeeper. */
    public JadwalJaga susunJadwal(Staff zookeeper, LocalDate tanggal, Shift shift) throws InvalidStaffRoleException {
        if (!zookeeper.bisaSebagai(RoleStaff.ZOOKEEPER)) {
            throw new InvalidStaffRoleException("Koordinator hanya menyusun jadwal untuk zookeeper");
        }
        return new JadwalJaga(zookeeper, this, tanggal, shift);
    }

    /** Membuat template jadwal makan per spesies. */
    public TemplateMakan kelolaTemplate(Spesies spesies, ItemGudang pakan, LocalTime jam, BigDecimal takaran) {
        return new TemplateMakan(spesies, pakan, jam, takaran);
    }
}
