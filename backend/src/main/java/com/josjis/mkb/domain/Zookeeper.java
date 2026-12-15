package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.RoleStaff;
import com.josjis.mkb.exception.ZooException;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import java.util.Set;

/** Mengurus hewan dan kandang: daftar/pindah hewan, catat kondisi, beri pakan, ajukan permintaan pakan. */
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
        return Set.of("daftarHewan", "catatKondisi", "catatKebersihan", "pindahHewan", "beriPakan",
                "ajukanPermintaanPakan", "lihatJadwalSaya", "ajukanTukarShift", "lihatStok");
    }

    /** Memindahkan hewan ke kandang lain; validasi spesies & kapasitas ada di Hewan.pindahKandang(). */
    public RiwayatPindah pindahHewan(Hewan hewan, Kandang tujuan, String alasan) throws ZooException {
        Kandang asal = hewan.pindahKandang(tujuan);
        return new RiwayatPindah(hewan, asal, tujuan, this, alasan);
    }

    /** Mencatat pemberian pakan pada tugas makan. */
    public void beriPakan(TugasMakan tugas, BigDecimal diberikan, BigDecimal sisa) throws ZooException {
        tugas.catatPemberian(this, diberikan, sisa);
    }
}
