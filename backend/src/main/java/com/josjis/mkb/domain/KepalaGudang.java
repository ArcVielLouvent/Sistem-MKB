package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.RoleStaff;
import com.josjis.mkb.domain.enums.SumberMutasi;
import com.josjis.mkb.exception.InvalidStateException;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

/** Staf gudang dengan wewenang tambahan: setujui permintaan obat & pengadaan, koreksi stok, lihat log (EXTENDS StafGudang). */
@Entity
@DiscriminatorValue("KEPALA_GUDANG")
public class KepalaGudang extends StafGudang {

    protected KepalaGudang() {
    }

    KepalaGudang(String nama, String username, String passwordHash) {
        super(nama, username, passwordHash);
    }

    @Override
    public RoleStaff getRole() {
        return RoleStaff.KEPALA_GUDANG;
    }

    @Override
    public Set<String> getHakAkses() {
        Set<String> hak = new HashSet<>(super.getHakAkses());
        hak.addAll(Set.of("setujuiPermintaanObat", "setujuiPengadaan", "periksaOpname", "koreksiStok",
                "lihatLogMutasi"));
        return hak;
    }

    /** Koreksi stok ke angka baru. Alasan WAJIB; mutasi KOREKSI dicatat. */
    public LogStok koreksiStok(ItemGudang item, BigDecimal stokBaru, String alasan) throws InvalidStateException {
        if (alasan == null || alasan.isBlank()) {
            throw new InvalidStateException("Koreksi stok wajib disertai alasan");
        }
        BigDecimal selisih = item.koreksiStok(stokBaru);
        return new LogStok(item, this, null, null, com.josjis.mkb.domain.enums.TipeMutasi.KOREKSI,
                SumberMutasi.OPNAME, selisih);
    }
}
