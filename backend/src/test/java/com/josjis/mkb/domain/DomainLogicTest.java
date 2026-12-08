package com.josjis.mkb.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.josjis.mkb.domain.enums.JenisItem;
import com.josjis.mkb.domain.enums.RoleStaff;
import com.josjis.mkb.domain.enums.StatusPakan;
import com.josjis.mkb.domain.enums.StatusTiket;
import com.josjis.mkb.exception.EnclosureFullException;
import com.josjis.mkb.exception.InsufficientStockException;
import com.josjis.mkb.exception.InvalidItemTypeException;
import com.josjis.mkb.exception.InvalidStateException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** Tes unit murni untuk aturan bisnis di domain (tanpa Spring/DB). */
class DomainLogicTest {

    private static final BCryptPasswordEncoder ENC = new BCryptPasswordEncoder(4);

    private static Staff zookeeper() {
        return Staff.buat(RoleStaff.ZOOKEEPER, "Budi", "budi", ENC.encode("rahasia1"));
    }

    // ---------- Staff (inheritance + polymorphism) ----------

    @Test
    void factoryMembuatSubclassSesuaiPeran() {
        assertInstanceOf(Admin.class, Staff.buat(RoleStaff.ADMIN, "A", "a", "h"));
        assertInstanceOf(Zookeeper.class, Staff.buat(RoleStaff.ZOOKEEPER, "Z", "z", "h"));
        assertInstanceOf(DokterHewan.class, Staff.buat(RoleStaff.DOKTER_HEWAN, "D", "d", "h"));
        assertInstanceOf(StaffGudang.class, Staff.buat(RoleStaff.STAFF_GUDANG, "G", "g", "h"));
    }

    @Test
    void hakAksesBerbedaPerPeran() {
        assertTrue(Staff.buat(RoleStaff.ADMIN, "A", "a", "h").getHakAkses().contains("lihatLaporan"));
        assertTrue(Staff.buat(RoleStaff.ZOOKEEPER, "Z", "z", "h").getHakAkses().contains("beriPakan"));
        assertTrue(Staff.buat(RoleStaff.DOKTER_HEWAN, "D", "d", "h").getHakAkses().contains("catatRekamMedis"));
        assertTrue(Staff.buat(RoleStaff.STAFF_GUDANG, "G", "g", "h").getHakAkses().contains("catatMutasi"));
        assertFalse(Staff.buat(RoleStaff.ZOOKEEPER, "Z", "z", "h").getHakAkses().contains("lihatLaporan"));
    }

    @Test
    void loginMemeriksaHashBcrypt() {
        Staff s = zookeeper();
        assertTrue(s.login("rahasia1", ENC));
        assertFalse(s.login("salah", ENC));
        assertFalse(s.login(null, ENC));
        assertTrue(s.logout());
    }

    // ---------- ItemGudang ----------

    @Test
    void stokBertambahDanBerkurang() throws Exception {
        ItemGudang item = new ItemGudang("Daging", JenisItem.PAKAN, 10, "kg");
        item.tambahStok(5);
        item.kurangiStok(12);
        assertEquals(3, item.getJumlahStok());
    }

    @Test
    void stokTidakBolehMinus() {
        ItemGudang item = new ItemGudang("Daging", JenisItem.PAKAN, 2, "kg");
        assertThrows(InsufficientStockException.class, () -> item.kurangiStok(3));
        assertEquals(2, item.getJumlahStok());
        assertThrows(IllegalArgumentException.class, () -> item.tambahStok(0));
    }

    // ---------- Kandang & Hewan ----------

    @Test
    void kandangPenuhMenolakHewanBaru() throws Exception {
        Kandang k = new Kandang("Savana", 1, "BERSIH");
        assertEquals(1, k.cekKapasitas());
        Hewan pertama = new Hewan(k, "Simba", "Singa", 5, "SEHAT");
        k.getDaftarHewan().add(pertama);
        assertEquals(0, k.cekKapasitas());
        assertThrows(EnclosureFullException.class, () -> new Hewan(k, "Nala", "Singa", 4, "SEHAT"));
    }

    @Test
    void pindahKandangMemeriksaKapasitasTujuan() throws Exception {
        Kandang asal = new Kandang("A", 2, "BERSIH");
        Kandang penuh = new Kandang("B", 1, "BERSIH");
        Hewan penghuni = new Hewan(penuh, "X", "Zebra", 3, "SEHAT");
        penuh.getDaftarHewan().add(penghuni);
        Hewan h = new Hewan(asal, "Y", "Zebra", 2, "SEHAT");
        assertThrows(EnclosureFullException.class, () -> h.pindahKandang(penuh));
        assertEquals("A", h.getKandang().getZona());
    }

    @Test
    void validasiInputDomain() {
        assertThrows(IllegalArgumentException.class, () -> new Kandang("A", 0, "BERSIH"));
        Kandang k = new Kandang("A", 3, "BERSIH");
        assertThrows(IllegalArgumentException.class, () -> new Hewan(k, "X", "Y", -1, "SEHAT"));
    }

    // ---------- PemberianPakan ----------

    @Test
    void pemberianPakanMemotongStokSekali() throws Exception {
        Kandang k = new Kandang("A", 2, "BERSIH");
        Hewan h = new Hewan(k, "Simba", "Singa", 5, "SEHAT");
        ItemGudang pakan = new ItemGudang("Daging", JenisItem.PAKAN, 10, "kg");
        PemberianPakan p = new PemberianPakan(h, pakan, zookeeper(), LocalDateTime.now(), 4);
        assertEquals(StatusPakan.TERJADWAL, p.getStatus());
        p.catatPemberian();
        assertEquals(6, pakan.getJumlahStok());
        assertEquals(StatusPakan.SELESAI, p.getStatus());
        assertThrows(InvalidStateException.class, p::catatPemberian);
        assertEquals(6, pakan.getJumlahStok());
    }

    @Test
    void pemberianPakanGagalBilaStokKurang() throws Exception {
        Hewan h = new Hewan(new Kandang("A", 2, "BERSIH"), "Simba", "Singa", 5, "SEHAT");
        ItemGudang pakan = new ItemGudang("Daging", JenisItem.PAKAN, 1, "kg");
        PemberianPakan p = new PemberianPakan(h, pakan, zookeeper(), LocalDateTime.now(), 4);
        assertThrows(InsufficientStockException.class, p::catatPemberian);
        assertEquals(StatusPakan.TERJADWAL, p.getStatus());
        assertEquals(1, pakan.getJumlahStok());
    }

    // ---------- PenggunaanObat ----------

    @Test
    void obatHanyaBolehItemBerjenisObat() throws Exception {
        Hewan h = new Hewan(new Kandang("A", 2, "BERSIH"), "Simba", "Singa", 5, "SEHAT");
        Staff dokter = Staff.buat(RoleStaff.DOKTER_HEWAN, "Drh", "drh", "h");
        RekamMedis rm = new RekamMedis(h, dokter, LocalDate.now(), "Flu", "Istirahat");
        ItemGudang pakan = new ItemGudang("Daging", JenisItem.PAKAN, 10, "kg");
        PenggunaanObat salah = new PenggunaanObat(rm, pakan, "1x", 1);
        assertThrows(InvalidItemTypeException.class, salah::catatObat);

        ItemGudang obat = new ItemGudang("Amoxicillin", JenisItem.OBAT, 5, "strip");
        PenggunaanObat benar = new PenggunaanObat(rm, obat, "2x sehari", 2);
        benar.catatObat();
        assertEquals(3, obat.getJumlahStok());
        assertEquals(1, rm.getDaftarObat().size());
    }

    // ---------- Tiket ----------

    @Test
    void hitungHargaTiket() {
        JenisTiket dewasa = new JenisTiket("Dewasa", new BigDecimal("50000"), "");
        assertEquals(new BigDecimal("50000"), dewasa.hitungHarga());
        assertEquals(new BigDecimal("150000"), dewasa.hitungHarga(3));
        assertThrows(IllegalArgumentException.class, () -> dewasa.hitungHarga(0));
        assertThrows(IllegalArgumentException.class, () -> dewasa.ubah("X", new BigDecimal("-1"), ""));
    }

    @Test
    void scanQrHanyaBerhasilSekaliDanHargaDisalin() {
        JenisTiket dewasa = new JenisTiket("Dewasa", new BigDecimal("50000"), "");
        TransaksiTiket t = new TransaksiTiket(Staff.buat(RoleStaff.ADMIN, "A", "a", "h"), dewasa, "QR-1");
        assertEquals(StatusTiket.BELUM_DIPAKAI, t.getStatusTiket());
        assertTrue(t.scanQR());
        assertFalse(t.scanQR());
        assertEquals(StatusTiket.TERPAKAI, t.getStatusTiket());

        dewasa.ubah("Dewasa", new BigDecimal("60000"), "");
        assertEquals(new BigDecimal("50000"), t.getHargaSatuan());
    }

    // ---------- Jadwal ----------

    @Test
    void jadwalMewajibkanTanggalDanShift() {
        Kandang k = new Kandang("A", 2, "BERSIH");
        assertThrows(IllegalArgumentException.class, () -> JadwalStaff.buatJadwal(zookeeper(), k, null, null));
    }
}
