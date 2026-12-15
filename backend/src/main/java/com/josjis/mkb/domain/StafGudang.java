package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.RoleStaff;
import com.josjis.mkb.exception.ZooException;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Mengelola master item, pengadaan, penyerahan barang sesuai permintaan, dan stok opname. */
@Entity
@DiscriminatorValue("STAF_GUDANG")
public class StafGudang extends Staff {

    protected StafGudang() {
    }

    StafGudang(String nama, String username, String passwordHash) {
        super(nama, username, passwordHash);
    }

    @Override
    public RoleStaff getRole() {
        return RoleStaff.STAF_GUDANG;
    }

    @Override
    public Set<String> getHakAkses() {
        return Set.of("kelolaMasterItem", "ajukanPengadaan", "catatPenerimaan", "serahkanBarang",
                "terimaPengembalian", "stokOpname", "lihatStok");
    }

    /** Menyerahkan barang sesuai permintaan yang sudah disetujui; mengembalikan mutasi keluar. */
    public List<LogStok> serahkan(Permintaan permintaan) throws ZooException {
        return permintaan.serahkan(this);
    }

    /** Menerima pengembalian sisa barang (mutasi masuk). */
    public List<LogStok> terimaKembali(Permintaan permintaan) throws ZooException {
        return permintaan.terimaKembali(this);
    }

    /** Mencatat penerimaan barang pengadaan (mutasi masuk). */
    public List<LogStok> catatPenerimaan(Pengadaan pengadaan, Map<Long, BigDecimal> diterima) throws ZooException {
        return pengadaan.terima(this, diterima);
    }
}
