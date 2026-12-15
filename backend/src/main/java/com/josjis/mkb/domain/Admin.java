package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.RoleStaff;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.util.List;
import java.util.Set;

/** Kelola akun, master data, tiket loket, jadwal dokter, laporan, audit. */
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
        return Set.of("kelolaAkun", "kelolaMaster", "catatTiket", "batalkanTiket", "lihatLaporan",
                "lihatAuditLog", "susunJadwalDokter");
    }

    /** Mencatat tiket loket: membuat transaksi lalu memindai QR (harga tarif disalin saat itu). */
    public TransaksiTiket catatTiket(JenisTiket jenis, String kodeQr) {
        TransaksiTiket t = new TransaksiTiket(jenis, this, kodeQr);
        t.scanQR();
        return t;
    }

    /** Menyusun jadwal jaga untuk dokter hewan (Admin yang berwenang untuk dokter). */
    public JadwalJaga susunJadwalDokter(Staff dokter, java.time.LocalDate tanggal, com.josjis.mkb.domain.enums.Shift shift)
            throws com.josjis.mkb.exception.InvalidStaffRoleException {
        if (dokter.getRole() != RoleStaff.DOKTER_HEWAN) {
            throw new com.josjis.mkb.exception.InvalidStaffRoleException("Admin hanya menyusun jadwal untuk dokter hewan");
        }
        return new JadwalJaga(dokter, this, tanggal, shift);
    }

    /** Laporan yang boleh dibuka Admin. */
    public List<String> lihatLaporan() {
        return List.of("pengunjung", "pendapatan", "operasional");
    }
}
