package com.josjis.mkb.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/** Alur end-to-end sesuai user flow dan system flow: login, RBAC, tiket, stok, hewan, kesehatan, jadwal, pakan. */
class ApiFlowTest extends ApiTestSupport {

    private static final AtomicInteger N = new AtomicInteger();

    record Akun(long id, String token) {
    }

    private String admin() {
        return login("admin", "admin12345");
    }

    private Akun akun(String role) {
        String u = role.toLowerCase() + "_" + N.incrementAndGet();
        Res r = post("/api/staff", admin(), Map.of("nama", u, "username", u, "password", "password123", "role", role));
        assertEquals(201, r.status(), () -> String.valueOf(r.body()));
        return new Akun(r.id(), login(u, "password123"));
    }

    private void status(int harapan, Res r) {
        assertEquals(harapan, r.status(), () -> "body: " + r.body());
    }

    private long dibuat(Res r) {
        status(201, r);
        return r.id();
    }

    private double angka(Object o) {
        return ((Number) o).doubleValue();
    }

    private String nama(String dasar) {
        return dasar + "-" + N.incrementAndGet();
    }

    // ---------------------------------------------------------------- autentikasi dan RBAC

    @Test
    void loginRbacDanAkunNonaktif() {
        assertEquals(401, get("/api/hewan", null).status());
        assertEquals(401, post("/api/auth/login", null, Map.of("username", "admin", "password", "salah")).status());
        assertEquals(401, post("/api/auth/login", null, Map.of("username", "tidak-ada", "password", "apa-saja")).status());
        assertEquals("ADMIN", get("/api/auth/me", admin()).map().get("role"));

        Akun zk = akun("ZOOKEEPER");
        Akun ko = akun("KOORDINATOR_ZOOKEEPER");
        status(403, get("/api/staff", zk.token()));
        status(200, get("/api/staff", ko.token()));
        status(403, post("/api/spesies", zk.token(), Map.of("namaSpesies", nama("X"), "kategori", "K", "jenisPakan", "P")));
        status(400, post("/api/staff", admin(), Map.of("nama", "x", "username", "pendek", "password", "123", "role", "ADMIN")));

        // ganti peran: Zookeeper -> Kepala Gudang
        Res ubah = put("/api/staff/" + zk.id(), admin(), Map.of("nama", "Baru", "role", "KEPALA_GUDANG"));
        status(200, ubah);
        assertEquals("KEPALA_GUDANG", ubah.map().get("role"));

        // nonaktifkan: token lama langsung tidak berlaku, login ditolak
        status(200, put("/api/staff/" + ko.id() + "/aktif", admin(), Map.of("aktif", false)));
        assertEquals(401, get("/api/auth/me", ko.token()).status());
        status(409, put("/api/staff/" + 1 + "/aktif", admin(), Map.of("aktif", false)));
    }

    // ---------------------------------------------------------------- tiket loket

    @Test
    void alurTiketLoketQrUnikHargaDisalinDanLaporan() {
        String kategori = nama("Dewasa");
        long jenis = dibuat(post("/api/jenis-tiket", admin(), Map.of("namaKategori", kategori, "hargaTiket", 50000)));
        String qr1 = nama("QR");
        String qr2 = nama("QR");
        Res t1 = post("/api/transaksi-tiket", admin(), Map.of("idJenisTiket", jenis, "kodeQr", qr1));
        status(201, t1);
        assertEquals("TERPAKAI", t1.map().get("statusTiket"));
        assertEquals(50000.0, angka(t1.map().get("hargaSatuan")));
        status(409, post("/api/transaksi-tiket", admin(), Map.of("idJenisTiket", jenis, "kodeQr", qr1)));
        status(403, post("/api/transaksi-tiket", akun("ZOOKEEPER").token(), Map.of("idJenisTiket", jenis, "kodeQr", nama("QR"))));

        status(200, put("/api/jenis-tiket/" + jenis, admin(), Map.of("namaKategori", kategori, "hargaTiket", 60000, "aktif", true)));
        Res t2 = post("/api/transaksi-tiket", admin(), Map.of("idJenisTiket", jenis, "kodeQr", qr2));
        status(201, t2);
        assertEquals(60000.0, angka(t2.map().get("hargaSatuan")));

        Res laporan = get("/api/laporan", admin());
        status(200, laporan);
        Map<String, Object> baris = ((List<Map<String, Object>>) (Object) laporan.map().get("perKategori")).stream()
                .filter(b -> kategori.equals(b.get("kategori"))).findFirst().orElseThrow();
        assertEquals(2, ((Number) baris.get("jumlah")).intValue());
        assertEquals(110000.0, angka(baris.get("pendapatan")));

        status(200, post("/api/transaksi-tiket/" + t1.id() + "/batal", admin(), null));
        status(409, post("/api/transaksi-tiket/" + t1.id() + "/batal", admin(), null));
        Res laporan2 = get("/api/laporan", admin());
        Map<String, Object> baris2 = ((List<Map<String, Object>>) (Object) laporan2.map().get("perKategori")).stream()
                .filter(b -> kategori.equals(b.get("kategori"))).findFirst().orElseThrow();
        assertEquals(60000.0, angka(baris2.get("pendapatan")));

        Res audit = get("/api/audit-log?limit=500", admin());
        assertTrue(audit.list().stream().anyMatch(a -> String.valueOf(a.get("aksi")).contains("CATAT_TIKET " + qr1)));
        status(403, get("/api/audit-log", akun("STAF_GUDANG").token()));
    }

    // ---------------------------------------------------------------- permintaan stok

    @Test
    void alurPermintaanPakanSampaiPengembalianDenganStokDanLog() {
        Akun gudang = akun("STAF_GUDANG");
        Akun kepala = akun("KEPALA_GUDANG");
        Akun zk = akun("ZOOKEEPER");
        Akun ko = akun("KOORDINATOR_ZOOKEEPER");
        long item = dibuat(post("/api/item-gudang", gudang.token(), Map.of("jenis", "PAKAN", "namaItem", nama("Daging"), "satuan", "kg",
                "stokAwal", 10, "ambangMinimum", 2)));

        long p = dibuat(post("/api/permintaan/pakan", zk.token(), Map.of("items", List.of(Map.of("idItem", item, "jumlah", 4)))));
        status(403, put("/api/permintaan/" + p + "/setuju", zk.token(), null));
        status(409, put("/api/permintaan/" + p + "/setuju", kepala.token(), null));
        status(409, post("/api/permintaan/" + p + "/serahkan", gudang.token(), null));
        status(200, put("/api/permintaan/" + p + "/setuju", ko.token(), null));
        status(403, post("/api/permintaan/" + p + "/serahkan", zk.token(), null));

        Res serah = post("/api/permintaan/" + p + "/serahkan", gudang.token(), null);
        status(200, serah);
        assertEquals("DISERAHKAN", serah.map().get("status"));
        assertEquals(6.0, angka(get("/api/item-gudang/" + item, zk.token()).map().get("jumlahStok")));

        status(200, post("/api/permintaan/" + p + "/terima", zk.token(), null));
        status(200, post("/api/permintaan/" + p + "/kembalikan", zk.token(), Map.of("sisa", Map.of(String.valueOf(item), 1.5))));
        Res selesai = post("/api/permintaan/" + p + "/terima-kembali", gudang.token(), null);
        status(200, selesai);
        assertEquals("SELESAI", selesai.map().get("status"));
        assertEquals(7.5, angka(get("/api/item-gudang/" + item, zk.token()).map().get("jumlahStok")));

        Res log = get("/api/log-stok?idItem=" + item, kepala.token());
        status(200, log);
        assertEquals(3, log.list().size());
        status(403, get("/api/log-stok", gudang.token()));

        // stok tidak cukup: 409 dan stok tidak berubah (rollback)
        long besar = dibuat(post("/api/permintaan/pakan", zk.token(), Map.of("items", List.of(Map.of("idItem", item, "jumlah", 100)))));
        status(200, put("/api/permintaan/" + besar + "/setuju", ko.token(), null));
        status(409, post("/api/permintaan/" + besar + "/serahkan", gudang.token(), null));
        assertEquals(7.5, angka(get("/api/item-gudang/" + item, zk.token()).map().get("jumlahStok")));

        // tolak wajib beralasan
        long tolak = dibuat(post("/api/permintaan/pakan", zk.token(), Map.of("items", List.of(Map.of("idItem", item, "jumlah", 1)))));
        status(400, put("/api/permintaan/" + tolak + "/tolak", ko.token(), Map.of("alasan", " ")));
        Res ditolak = put("/api/permintaan/" + tolak + "/tolak", ko.token(), Map.of("alasan", "belum perlu"));
        status(200, ditolak);
        assertEquals("DITOLAK", ditolak.map().get("status"));
    }

    @Test
    void stokMenipisDanPermintaanObatDenganBarangSalahJenis() {
        Akun gudang = akun("STAF_GUDANG");
        Akun dokter = akun("DOKTER_HEWAN");
        String nm = nama("Pakan tipis");
        long tipis = dibuat(post("/api/item-gudang", gudang.token(), Map.of("jenis", "PAKAN", "namaItem", nm, "satuan", "kg",
                "stokAwal", 1, "ambangMinimum", 5)));
        Res menipis = get("/api/item-gudang/menipis", dokter.token());
        status(200, menipis);
        assertTrue(menipis.list().stream().anyMatch(i -> nm.equals(i.get("namaItem"))));
        status(409, post("/api/permintaan/obat", dokter.token(), Map.of("items", List.of(Map.of("idItem", tipis, "jumlah", 1)))));
        status(403, post("/api/permintaan/pakan", dokter.token(), Map.of("items", List.of(Map.of("idItem", tipis, "jumlah", 1)))));
    }

    // ---------------------------------------------------------------- hewan dan kesehatan

    @Test
    void alurHewanKandangRekamMedisDanKarantina() {
        Akun zk = akun("ZOOKEEPER");
        Akun ko = akun("KOORDINATOR_ZOOKEEPER");
        Akun dokter = akun("DOKTER_HEWAN");
        long singa = dibuat(post("/api/spesies", admin(), Map.of("namaSpesies", nama("Singa"), "kategori", "Mamalia", "jenisPakan", "Daging")));
        long gajah = dibuat(post("/api/spesies", admin(), Map.of("namaSpesies", nama("Gajah"), "kategori", "Mamalia", "jenisPakan", "Tumbuhan")));
        long kSinga = dibuat(post("/api/kandang", ko.token(), Map.of("kode", nama("S"), "zona", "A", "kapasitasMaks", 1, "tipe", "REGULER", "idSpesies", singa)));
        String kodeKarantina = nama("Q");
        long kQ = dibuat(post("/api/kandang", ko.token(), Map.of("kode", kodeKarantina, "zona", "Klinik", "kapasitasMaks", 1, "tipe", "KARANTINA", "idSpesies", singa)));
        long kGajah = dibuat(post("/api/kandang", ko.token(), Map.of("kode", nama("G"), "zona", "B", "kapasitasMaks", 2, "tipe", "REGULER", "idSpesies", gajah)));
        status(403, post("/api/kandang", zk.token(), Map.of("kode", nama("X"), "zona", "A", "kapasitasMaks", 1, "tipe", "REGULER", "idSpesies", singa)));

        status(409, post("/api/hewan", zk.token(), Map.of("idSpesies", gajah, "idKandang", kSinga, "namaHewan", "Salah", "umur", 3)));
        long simba = dibuat(post("/api/hewan", zk.token(), Map.of("idSpesies", singa, "idKandang", kSinga, "namaHewan", "Simba", "umur", 5)));
        status(409, post("/api/hewan", zk.token(), Map.of("idSpesies", singa, "idKandang", kSinga, "namaHewan", "Nala", "umur", 4)));
        long dumbo = dibuat(post("/api/hewan", zk.token(), Map.of("idSpesies", gajah, "idKandang", kGajah, "namaHewan", "Dumbo", "umur", 9)));

        // dokter belum punya spesialisasi
        status(409, put("/api/hewan/" + simba + "/status", dokter.token(), Map.of("status", "SAKIT")));
        status(200, put("/api/staff/" + dokter.id() + "/spesialisasi", admin(), Map.of("idSpesies", List.of(singa))));
        status(200, put("/api/hewan/" + simba + "/status", dokter.token(), Map.of("status", "SAKIT")));
        status(409, post("/api/rekam-medis", dokter.token(), Map.of("idHewan", dumbo, "jenis", "PERIKSA", "diagnosis", "flu", "tindakan", "istirahat")));
        status(400, post("/api/rekam-medis", dokter.token(), Map.of("idHewan", simba, "jenis", "VAKSIN", "diagnosis", "rutin", "tindakan", "suntik")));

        Res rekam = post("/api/rekam-medis", dokter.token(), Map.of("idHewan", simba, "jenis", "PERIKSA", "diagnosis", "virus", "tindakan",
                "isolasi", "statusBaru", "MENULAR"));
        status(201, rekam);
        assertEquals(true, rekam.map().get("sarankanKarantina"));
        assertEquals("MENULAR", rekam.map().get("statusHewan"));
        Res vaksin = post("/api/rekam-medis", dokter.token(), Map.of("idHewan", simba, "jenis", "VAKSIN", "namaVaksin", "Rabies", "diagnosis", "rutin",
                "tindakan", "suntik"));
        status(201, vaksin);
        assertEquals("Rabies", vaksin.map().get("namaVaksin"));
        assertEquals(2, get("/api/rekam-medis?idHewan=" + simba, dokter.token()).list().size());

        // dokter hanya boleh memindahkan ke karantina
        status(403, post("/api/hewan/" + simba + "/pindah", dokter.token(), Map.of("idKandangTujuan", kSinga)));
        Res pindah = post("/api/hewan/" + simba + "/pindah", dokter.token(), Map.of("idKandangTujuan", kQ, "alasan", "menular"));
        status(200, pindah);
        assertEquals(kodeKarantina, pindah.map().get("kandangTujuan"));
        assertEquals(1, get("/api/hewan/" + simba + "/riwayat-pindah", zk.token()).list().size());
        assertEquals(1.0, angka(get("/api/kandang/" + kSinga, zk.token()).map().get("sisaKapasitas")));

        status(201, post("/api/kandang/" + kSinga + "/kebersihan", zk.token(), Map.of("kondisi", "KOTOR")));
        status(201, post("/api/hewan/" + simba + "/kondisi", zk.token(), Map.of("nafsuMakan", "menurun", "perilaku", "lesu")));
        status(403, post("/api/hewan/" + simba + "/kondisi", dokter.token(), Map.of("nafsuMakan", "x", "perilaku", "y")));
    }

    // ---------------------------------------------------------------- jadwal jaga

    @Test
    void alurJadwalJagaValidasiBentrokDanTukarShift() {
        Akun ko = akun("KOORDINATOR_ZOOKEEPER");
        Akun zk = akun("ZOOKEEPER");
        Akun dokter = akun("DOKTER_HEWAN");
        Map<String, Object> jadwalZk = Map.of("idStaff", zk.id(), "tanggal", "2030-01-10", "shift", "PAGI");
        long j = dibuat(post("/api/jadwal-jaga", ko.token(), jadwalZk));
        status(409, post("/api/jadwal-jaga", ko.token(), jadwalZk));
        status(403, post("/api/jadwal-jaga", ko.token(), Map.of("idStaff", dokter.id(), "tanggal", "2030-01-10", "shift", "PAGI")));
        status(201, post("/api/jadwal-jaga", admin(), Map.of("idStaff", dokter.id(), "tanggal", "2030-01-10", "shift", "PAGI")));
        status(403, post("/api/jadwal-jaga", admin(), Map.of("idStaff", zk.id(), "tanggal", "2030-01-11", "shift", "PAGI")));
        status(403, post("/api/jadwal-jaga", zk.token(), jadwalZk));

        assertEquals(1, get("/api/jadwal-jaga/saya", zk.token()).list().size());
        assertEquals(1, get("/api/jadwal-jaga/saya", dokter.token()).list().size());

        long tukar = dibuat(post("/api/tukar-shift", zk.token(), Map.of("idJadwal", j)));
        status(409, post("/api/tukar-shift", zk.token(), Map.of("idJadwal", j)));
        status(403, put("/api/tukar-shift/" + tukar + "/setuju", zk.token(), null));
        Res setuju = put("/api/tukar-shift/" + tukar + "/setuju", ko.token(), null);
        status(200, setuju);
        assertEquals("DISETUJUI", setuju.map().get("status"));
        assertEquals(true, get("/api/jadwal-jaga/saya", zk.token()).list().get(0).get("dibebaskan"));
        status(409, put("/api/tukar-shift/" + tukar + "/tolak", ko.token(), null));
    }

    // ---------------------------------------------------------------- tugas makan harian

    @Test
    void alurTugasMakanDibuatDariTemplateDanHanyaDiberikanZookeeperAreaItu() {
        Akun ko = akun("KOORDINATOR_ZOOKEEPER");
        Akun zkA = akun("ZOOKEEPER");
        Akun zkB = akun("ZOOKEEPER");
        Akun gudang = akun("STAF_GUDANG");
        long spesies = dibuat(post("/api/spesies", admin(), Map.of("namaSpesies", nama("Harimau"), "kategori", "Mamalia", "jenisPakan", "Daging")));
        long kandang = dibuat(post("/api/kandang", ko.token(), Map.of("kode", nama("H"), "zona", "A", "kapasitasMaks", 3, "tipe", "REGULER", "idSpesies", spesies)));
        dibuat(post("/api/hewan", zkA.token(), Map.of("idSpesies", spesies, "idKandang", kandang, "namaHewan", "Raja", "umur", 6)));
        long pakan = dibuat(post("/api/item-gudang", gudang.token(), Map.of("jenis", "PAKAN", "namaItem", nama("Ayam"), "satuan", "kg",
                "stokAwal", 20, "ambangMinimum", 2)));
        long obat = dibuat(post("/api/item-gudang", gudang.token(), Map.of("jenis", "OBAT", "namaItem", nama("Vitamin"), "satuan", "btl",
                "stokAwal", 5, "ambangMinimum", 1)));

        status(400, post("/api/template-makan", ko.token(), Map.of("idSpesies", spesies, "idItem", obat, "jamMakan", "08:00", "takaranPerEkor", 2.5)));
        status(403, post("/api/template-makan", zkA.token(), Map.of("idSpesies", spesies, "idItem", pakan, "jamMakan", "08:00", "takaranPerEkor", 2.5)));
        dibuat(post("/api/template-makan", ko.token(), Map.of("idSpesies", spesies, "idItem", pakan, "jamMakan", "08:00", "takaranPerEkor", 2.5)));
        dibuat(post("/api/penugasan-area", ko.token(), Map.of("idStaff", zkA.id(), "idSpesies", spesies)));
        status(409, post("/api/penugasan-area", ko.token(), Map.of("idStaff", gudang.id(), "idSpesies", spesies)));

        Res gen = post("/api/tugas-makan/generate?tanggal=2030-02-01", ko.token(), null);
        status(200, gen);
        assertEquals(1, ((Number) gen.map().get("tugasBaru")).intValue());
        assertEquals(0, ((Number) post("/api/tugas-makan/generate?tanggal=2030-02-01", ko.token(), null).map().get("tugasBaru")).intValue());

        Res tugasA = get("/api/tugas-makan?tanggal=2030-02-01", zkA.token());
        assertEquals(1, tugasA.list().size());
        assertEquals(0, get("/api/tugas-makan?tanggal=2030-02-01", zkB.token()).list().size());
        long idTugas = ((Number) tugasA.list().get(0).get("id")).longValue();

        status(409, post("/api/tugas-makan/" + idTugas + "/beri", zkB.token(), Map.of("jumlahDiberikan", 2.5, "sisa", 0)));
        status(400, post("/api/tugas-makan/" + idTugas + "/beri", zkA.token(), Map.of("jumlahDiberikan", 1, "sisa", 2)));
        Res beri = post("/api/tugas-makan/" + idTugas + "/beri", zkA.token(), Map.of("jumlahDiberikan", 2.5, "sisa", 0.5));
        status(200, beri);
        assertEquals("SELESAI", beri.map().get("status"));
        status(409, post("/api/tugas-makan/" + idTugas + "/beri", zkA.token(), Map.of("jumlahDiberikan", 2.5, "sisa", 0)));

        Res laporan = get("/api/laporan-harian?tanggal=2030-02-01", ko.token());
        status(200, laporan);
        assertEquals(1, ((Number) laporan.map().get("selesai")).intValue());
        status(403, get("/api/laporan-harian?tanggal=2030-02-01", zkA.token()));
    }

    // ---------------------------------------------------------------- pengadaan dan opname

    @Test
    void alurPengadaanDanStokOpname() {
        Akun gudang = akun("STAF_GUDANG");
        Akun kepala = akun("KEPALA_GUDANG");
        long item = dibuat(post("/api/item-gudang", gudang.token(), Map.of("jenis", "OBAT", "namaItem", nama("Obat"), "satuan", "btl",
                "stokAwal", 2, "ambangMinimum", 5, "kadaluarsa", "2099-01-01")));

        long adaan = dibuat(post("/api/pengadaan", gudang.token(), Map.of("items", List.of(Map.of("idItem", item, "jumlah", 10)))));
        status(403, put("/api/pengadaan/" + adaan + "/setuju", gudang.token(), null));
        status(409, post("/api/pengadaan/" + adaan + "/terima", gudang.token(), null));
        status(200, put("/api/pengadaan/" + adaan + "/setuju", kepala.token(), null));
        Res terima = post("/api/pengadaan/" + adaan + "/terima", gudang.token(), null);
        status(200, terima);
        assertEquals("DITERIMA", terima.map().get("status"));
        assertEquals(12.0, angka(get("/api/item-gudang/" + item, gudang.token()).map().get("jumlahStok")));

        long adaanKepala = dibuat(post("/api/pengadaan", kepala.token(), Map.of("items", List.of(Map.of("idItem", item, "jumlah", 1)))));
        status(409, put("/api/pengadaan/" + adaanKepala + "/setuju", kepala.token(), null));

        long opname = dibuat(post("/api/stok-opname", gudang.token(), Map.of("hitungan", List.of(Map.of("idItem", item, "jumlah", 10)))));
        status(403, post("/api/stok-opname/" + opname + "/periksa", gudang.token(), Map.of("alasan", Map.of())));
        status(409, post("/api/stok-opname/" + opname + "/periksa", kepala.token(), Map.of("alasan", Map.of())));
        Res periksa = post("/api/stok-opname/" + opname + "/periksa", kepala.token(), Map.of("alasan", Map.of(String.valueOf(item), "botol pecah")));
        status(200, periksa);
        assertEquals("DIPERIKSA", periksa.map().get("status"));
        assertEquals(10.0, angka(get("/api/item-gudang/" + item, gudang.token()).map().get("jumlahStok")));
        assertFalse(get("/api/log-stok?idItem=" + item, kepala.token()).list().isEmpty());
    }
}
