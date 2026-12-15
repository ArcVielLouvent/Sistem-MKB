package com.josjis.mkb.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.josjis.mkb.domain.enums.*;
import com.josjis.mkb.exception.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/** Tes unit murni untuk aturan PBO di entity: pewarisan, polimorfisme, kontrak, enkapsulasi, exception. */
class DomainLogicTest {

    private static long urut = 100;

    private static <T extends BaseEntity> T beriId(T e) {
        ReflectionTestUtils.setField(e, "id", ++urut);
        return e;
    }

    private static Staff staff(RoleStaff role) {
        return beriId(Staff.buat(role, role.name(), role.name().toLowerCase(), "hash"));
    }

    private static BigDecimal d(String v) {
        return new BigDecimal(v);
    }

    private static Spesies spesies(String nama) {
        return beriId(new Spesies(nama, "Mamalia", "Daging"));
    }

    private static Kandang kandang(String kode, int kapasitas, TipeKandang tipe, Spesies s) {
        return beriId(new Kandang(kode, "Zona", kapasitas, tipe, s));
    }

    private static ItemGudang item(JenisItem jenis, String stok, String ambang) {
        return beriId(ItemGudang.buat(jenis, "Barang " + jenis, "kg", d(stok), d(ambang), jenis == JenisItem.OBAT ? LocalDate.now().plusDays(30) : null));
    }

    // ---------- Pewarisan dan polimorfisme ----------

    @Test
    void factoryMembuatSubclassSesuaiPeranDanHakAksesBerbeda() {
        for (RoleStaff r : RoleStaff.values()) {
            assertEquals(r, staff(r).getRole());
        }
        assertTrue(staff(RoleStaff.KOORDINATOR_ZOOKEEPER) instanceof Zookeeper);
        assertTrue(staff(RoleStaff.KEPALA_GUDANG) instanceof StafGudang);
        assertTrue(staff(RoleStaff.KOORDINATOR_ZOOKEEPER).getHakAkses().containsAll(staff(RoleStaff.ZOOKEEPER).getHakAkses()));
        assertTrue(staff(RoleStaff.KEPALA_GUDANG).getHakAkses().contains("koreksiStok"));
        assertFalse(staff(RoleStaff.STAF_GUDANG).getHakAkses().contains("koreksiStok"));
    }

    @Test
    void peranMewarisiPeranInduk() {
        assertTrue(RoleStaff.KOORDINATOR_ZOOKEEPER.bisaSebagai(RoleStaff.ZOOKEEPER));
        assertTrue(RoleStaff.KEPALA_GUDANG.bisaSebagai(RoleStaff.STAF_GUDANG));
        assertFalse(RoleStaff.ZOOKEEPER.bisaSebagai(RoleStaff.KOORDINATOR_ZOOKEEPER));
        assertFalse(RoleStaff.STAF_GUDANG.bisaSebagai(RoleStaff.KEPALA_GUDANG));
        assertFalse(RoleStaff.DOKTER_HEWAN.bisaSebagai(RoleStaff.ZOOKEEPER));
    }

    @Test
    void akunNonaktifTidakBisaLogin() {
        Staff s = staff(RoleStaff.ADMIN);
        org.springframework.security.crypto.password.PasswordEncoder enc = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
        s.ubahPasswordHash(enc.encode("rahasia123"));
        assertTrue(s.login("rahasia123", enc));
        assertFalse(s.login("salah", enc));
        s.setAktif(false);
        assertFalse(s.login("rahasia123", enc));
    }

    // ---------- Kandang dan hewan ----------

    @Test
    void hewanDitolakBilaSpesiesTidakCocokAtauKandangPenuh() throws Exception {
        Spesies singa = spesies("Singa");
        Spesies gajah = spesies("Gajah");
        Kandang k = kandang("K1", 1, TipeKandang.REGULER, singa);
        assertThrows(SpeciesMismatchException.class, () -> new Hewan(gajah, k, "Dumbo", 3));
        new Hewan(singa, k, "Simba", 4);
        assertEquals(0, k.cekKapasitas());
        assertThrows(EnclosureFullException.class, () -> new Hewan(singa, k, "Nala", 4));
    }

    @Test
    void pindahKandangMemeriksaSpesiesKapasitasDanMemperbaruiKeduaSisi() throws Exception {
        Spesies singa = spesies("Singa");
        Kandang asal = kandang("A", 2, TipeKandang.REGULER, singa);
        Kandang tujuan = kandang("B", 1, TipeKandang.KARANTINA, singa);
        Kandang lain = kandang("C", 1, TipeKandang.REGULER, spesies("Gajah"));
        Hewan h = new Hewan(singa, asal, "Simba", 4);
        Hewan penuh = new Hewan(singa, tujuan, "Mufasa", 9);
        assertThrows(SpeciesMismatchException.class, () -> h.pindahKandang(lain));
        assertThrows(EnclosureFullException.class, () -> h.pindahKandang(tujuan));
        penuh.nonaktifkan();
        assertSame(asal, h.pindahKandang(tujuan));
        assertEquals(2, asal.cekKapasitas());
        assertEquals(0, tujuan.cekKapasitas());
        assertTrue(tujuan.isKarantina());
    }

    @Test
    void zookeeperMemindahHewanMenghasilkanRiwayat() throws Exception {
        Spesies singa = spesies("Singa");
        Kandang a = kandang("A", 1, TipeKandang.REGULER, singa);
        Kandang b = kandang("B", 1, TipeKandang.REGULER, singa);
        Hewan h = new Hewan(singa, a, "Simba", 4);
        Zookeeper z = (Zookeeper) staff(RoleStaff.ZOOKEEPER);
        RiwayatPindah r = z.pindahHewan(h, b, "Perawatan");
        assertSame(a, r.getKandangAsal());
        assertSame(b, r.getKandangTujuan());
        assertSame(b, h.getKandang());
    }

    // ---------- Gudang ----------

    @Test
    void stokTidakBolehMinusDanOverloadTambahStokButuhAlasan() throws Exception {
        ItemGudang i = item(JenisItem.PAKAN, "10", "5");
        i.kurangiStok(d("3"));
        assertEquals(0, d("7").compareTo(i.getJumlahStok()));
        assertThrows(InsufficientStockException.class, () -> i.kurangiStok(d("8")));
        assertThrows(IllegalArgumentException.class, () -> i.tambahStok(d("1"), " "));
        i.tambahStok(d("1"), "hibah");
        assertEquals(0, d("8").compareTo(i.getJumlahStok()));
        assertFalse(i.stokMenipis());
        i.kurangiStok(d("3"));
        assertTrue(i.stokMenipis());
    }

    @Test
    void obatKedaluwarsaTidakBolehDipakai() {
        ItemGudang basi = ItemGudang.buat(JenisItem.OBAT, "Obat", "btl", d("5"), d("1"), LocalDate.now().minusDays(1));
        assertThrows(InvalidStateException.class, basi::validasiPemakaian);
        ItemGudang baik = item(JenisItem.OBAT, "5", "1");
        assertTrue(baik instanceof ItemObat);
        assertEquals(JenisItem.PAKAN, item(JenisItem.PAKAN, "1", "1").getJenis());
    }

    @Test
    void alurPermintaanPakanDariAjuanSampaiPengembalian() throws Exception {
        Staff pemohon = staff(RoleStaff.ZOOKEEPER);
        Staff koordinator = staff(RoleStaff.KOORDINATOR_ZOOKEEPER);
        Staff gudang = staff(RoleStaff.STAF_GUDANG);
        ItemGudang daging = item(JenisItem.PAKAN, "10", "2");
        Permintaan p = new PermintaanPakan(pemohon);
        p.tambahItem(daging, d("4"));
        p.ajukan();

        assertThrows(ApprovalException.class, () -> p.setuju(pemohon));
        assertThrows(ApprovalException.class, () -> p.setuju(gudang));
        assertThrows(InvalidStateException.class, () -> p.serahkan(gudang));
        p.setuju(koordinator);
        assertEquals(StatusPermintaan.DISETUJUI, p.getStatus());

        List<LogStok> keluar = p.serahkan(gudang);
        assertEquals(1, keluar.size());
        assertEquals(TipeMutasi.KELUAR, keluar.get(0).getTipe());
        assertEquals(0, d("6").compareTo(daging.getJumlahStok()));

        assertThrows(ApprovalException.class, () -> p.konfirmasiTerima(gudang));
        p.konfirmasiTerima(pemohon);
        p.kembalikan(pemohon, Map.of(daging.getId(), d("1.5")));
        List<LogStok> masuk = p.terimaKembali(gudang);
        assertEquals(TipeMutasi.MASUK, masuk.get(0).getTipe());
        assertEquals(0, d("7.5").compareTo(daging.getJumlahStok()));
        assertEquals(StatusPermintaan.SELESAI, p.getStatus());
    }

    @Test
    void permintaanObatHanyaDisetujuiKepalaGudangDanJenisBarangHarusSama() throws Exception {
        Staff dokter = staff(RoleStaff.DOKTER_HEWAN);
        Permintaan p = new PermintaanObat(dokter);
        assertThrows(InvalidItemTypeException.class, () -> p.tambahItem(item(JenisItem.PAKAN, "5", "1"), d("1")));
        p.tambahItem(item(JenisItem.OBAT, "5", "1"), d("2"));
        p.ajukan();
        assertThrows(ApprovalException.class, () -> p.setuju(staff(RoleStaff.KOORDINATOR_ZOOKEEPER)));
        assertThrows(ApprovalException.class, () -> p.setuju(staff(RoleStaff.STAF_GUDANG)));
        p.tolak(staff(RoleStaff.KEPALA_GUDANG), "stok kosong");
        assertEquals(StatusPermintaan.DITOLAK, p.getStatus());
    }

    @Test
    void penyerahanGagalBilaStokKurang() throws Exception {
        Staff pemohon = staff(RoleStaff.ZOOKEEPER);
        ItemGudang sedikit = item(JenisItem.PAKAN, "1", "0");
        Permintaan p = new PermintaanPakan(pemohon);
        p.tambahItem(sedikit, d("5"));
        p.ajukan();
        p.setuju(staff(RoleStaff.KOORDINATOR_ZOOKEEPER));
        assertThrows(InsufficientStockException.class, () -> p.serahkan(staff(RoleStaff.STAF_GUDANG)));
    }

    @Test
    void pengadaanButuhKepalaGudangBukanPengajuDanMenambahStok() throws Exception {
        StafGudang pengaju = (StafGudang) staff(RoleStaff.STAF_GUDANG);
        Staff kepala = staff(RoleStaff.KEPALA_GUDANG);
        ItemGudang i = item(JenisItem.PAKAN, "2", "5");
        Pengadaan p = new Pengadaan(pengaju);
        p.tambahItem(i, d("10"));
        assertThrows(ApprovalException.class, () -> p.setuju(pengaju));
        p.setuju(kepala);
        List<LogStok> log = pengaju.catatPenerimaan(p, Map.of(i.getId(), d("8")));
        assertEquals(TipeMutasi.MASUK, log.get(0).getTipe());
        assertEquals(SumberMutasi.PENGADAAN, log.get(0).getSumber());
        assertEquals(0, d("10").compareTo(i.getJumlahStok()));
        assertEquals(StatusPengadaan.DITERIMA, p.getStatus());
    }

    @Test
    void opnameMewajibkanAlasanUntukSetiapSelisihLaluMengoreksiStok() throws Exception {
        StafGudang hitung = (StafGudang) staff(RoleStaff.STAF_GUDANG);
        KepalaGudang kepala = (KepalaGudang) staff(RoleStaff.KEPALA_GUDANG);
        ItemGudang a = item(JenisItem.PAKAN, "10", "1");
        ItemGudang b = item(JenisItem.OBAT, "5", "1");
        StokOpname op = new StokOpname(hitung);
        op.tambahHitungan(a, d("8"));
        op.tambahHitungan(b, d("5"));
        assertThrows(InvalidStateException.class, () -> op.periksa(kepala, Map.of()));
        List<LogStok> log = op.periksa(kepala, Map.of(a.getId(), "rusak dimakan tikus"));
        assertEquals(1, log.size());
        assertEquals(TipeMutasi.KOREKSI, log.get(0).getTipe());
        assertEquals(0, d("-2").compareTo(log.get(0).getJumlah()));
        assertEquals(0, d("8").compareTo(a.getJumlahStok()));
        assertEquals(StatusOpname.DIPERIKSA, op.getStatus());
        assertThrows(InvalidStateException.class, () -> op.periksa(kepala, Map.of()));
    }

    // ---------- Pakan, jadwal, kesehatan, tiket ----------

    @Test
    void tugasMakanSelesaiSekaliSajaDanSisaTidakBolehMelebihiPemberian() throws Exception {
        Spesies singa = spesies("Singa");
        Kandang k = kandang("A", 2, TipeKandang.REGULER, singa);
        Hewan h = new Hewan(singa, k, "Simba", 4);
        KoordinatorZookeeper kz = (KoordinatorZookeeper) staff(RoleStaff.KOORDINATOR_ZOOKEEPER);
        TemplateMakan t = kz.kelolaTemplate(singa, item(JenisItem.PAKAN, "50", "5"), LocalTime.of(8, 0), d("3"));
        TugasMakan tugas = t.buatTugasHarian(h, LocalDate.now());
        assertEquals(StatusTugas.TERJADWAL, tugas.getStatus());
        assertThrows(IllegalArgumentException.class, () -> kz.beriPakan(tugas, d("1"), d("2")));
        kz.beriPakan(tugas, d("3"), d("0.5"));
        assertEquals(StatusTugas.SELESAI, tugas.getStatus());
        assertThrows(InvalidStateException.class, () -> kz.beriPakan(tugas, d("3"), d("0")));
        assertThrows(IllegalArgumentException.class,
                () -> kz.kelolaTemplate(singa, item(JenisItem.OBAT, "5", "1"), LocalTime.NOON, d("1")));
    }

    @Test
    void tukarShiftHanyaDiputuskanKoordinatorBukanPengaju() throws Exception {
        KoordinatorZookeeper kz = (KoordinatorZookeeper) staff(RoleStaff.KOORDINATOR_ZOOKEEPER);
        Staff z = staff(RoleStaff.ZOOKEEPER);
        assertThrows(InvalidStaffRoleException.class, () -> kz.susunJadwal(staff(RoleStaff.DOKTER_HEWAN), LocalDate.now(), Shift.PAGI));
        JadwalJaga j = kz.susunJadwal(z, LocalDate.now(), Shift.PAGI);
        TukarShift t = j.ajukanTukar(z);
        assertThrows(ApprovalException.class, () -> t.setuju(z));
        assertThrows(ApprovalException.class, () -> t.setuju(staff(RoleStaff.ADMIN)));
        assertFalse(j.dibebaskan());
        t.setuju(kz);
        assertTrue(j.dibebaskan());
        assertThrows(ApprovalException.class, () -> t.tolak(kz));
    }

    @Test
    void dokterHanyaMenanganiSpesiesSpesialisasinyaDanVaksinButuhNama() throws Exception {
        Spesies singa = spesies("Singa");
        Spesies gajah = spesies("Gajah");
        Hewan simba = new Hewan(singa, kandang("A", 2, TipeKandang.REGULER, singa), "Simba", 4);
        Hewan dumbo = new Hewan(gajah, kandang("B", 2, TipeKandang.REGULER, gajah), "Dumbo", 9);
        DokterHewan dokter = (DokterHewan) staff(RoleStaff.DOKTER_HEWAN);
        dokter.setSpesialisasi(java.util.Set.of(singa));
        assertThrows(OutsideSpecializationException.class, () -> dokter.periksa(dumbo, "flu", "istirahat", null));
        Pemeriksaan p = dokter.periksa(simba, "flu", "istirahat", null);
        assertTrue(p.ringkasan().contains("Simba"));
        assertThrows(IllegalArgumentException.class, () -> dokter.vaksin(simba, " ", "rutin", "suntik", null));
        Vaksinasi v = dokter.vaksin(simba, "Rabies", "rutin", "suntik", null);
        assertEquals("VAKSIN", v.getJenis());
        simba.updateStatus(StatusKesehatan.MENULAR);
        assertTrue(simba.perluIsolasi());
        assertThrows(InvalidItemTypeException.class, () -> p.catatObat(item(JenisItem.PAKAN, "5", "1"), "1x", d("1")));
        p.catatObat(item(JenisItem.OBAT, "5", "1"), "2x sehari", d("2"));
        assertEquals(1, p.getPemakaianObat().size());
    }

    @Test
    void tiketMenyalinHargaSaatTransaksiDanBisaDibatalkanSekali() throws Exception {
        Admin admin = (Admin) staff(RoleStaff.ADMIN);
        JenisTiket dewasa = beriId(new JenisTiket("Dewasa", d("50000")));
        TransaksiTiket t = admin.catatTiket(dewasa, " QR-1 ");
        assertEquals("QR-1", t.getKodeQr());
        assertEquals(StatusTiket.TERPAKAI, t.getStatusTiket());
        dewasa.ubah("Dewasa", d("60000"), true);
        assertEquals(0, d("50000").compareTo(t.getHargaSatuan()));
        assertEquals(0, d("180000").compareTo(dewasa.hitungHarga(3)));
        assertEquals(0, d("60000").compareTo(dewasa.hitungHarga()));
        t.batalkan();
        assertThrows(InvalidStateException.class, t::batalkan);
        assertThrows(IllegalArgumentException.class, () -> admin.catatTiket(dewasa, " "));
        assertEquals(3, admin.lihatLaporan().size());
    }

    @Test
    void entityDiauditMembuatAuditLogYangBenar() throws Exception {
        Admin admin = (Admin) staff(RoleStaff.ADMIN);
        JenisTiket j = beriId(new JenisTiket("Anak", d("25000")));
        TransaksiTiket t = beriId(admin.catatTiket(j, "QR-9"));
        AuditLog a = t.keAuditLog();
        assertEquals("TransaksiTiket", a.getEntitas());
        assertEquals(t.getId(), a.getIdEntitas());
        assertTrue(a.getAksi().contains("QR-9"));
    }
}
