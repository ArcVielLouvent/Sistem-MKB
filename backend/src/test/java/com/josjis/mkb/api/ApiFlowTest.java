package com.josjis.mkb.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Skenario end-to-end mengikuti use case: tiap aktor memakai tokennya sendiri. */
class ApiFlowTest extends ApiTestSupport {

    private long buatStaff(String admin, String role, String username) {
        Res r = post("/api/staff", admin,
                Map.of("nama", "Staff " + username, "username", username, "password", "password123", "role", role));
        assertEquals(201, r.status(), "buat staff " + username);
        return r.id();
    }

    private int stok(String token, long idItem) {
        return ((Number) get("/api/item-gudang/" + idItem, token).map().get("jumlahStok")).intValue();
    }

    @Test
    void autentikasiDanHakAkses() {
        assertEquals(401, get("/api/kandang", null).status());
        assertEquals(401, get("/api/kandang", "token-ngawur").status());
        assertEquals(401, post("/api/auth/login", null, Map.of("username", "admin", "password", "salah")).status());
        assertEquals(400, post("/api/auth/login", null, Map.of("username", "", "password", "")).status());

        String admin = login("admin", "admin12345");
        Res me = get("/api/auth/me", admin);
        assertEquals(200, me.status());
        assertEquals("ADMIN", me.map().get("role"));

        buatStaff(admin, "ZOOKEEPER", "zk-rbac");
        String zk = login("zk-rbac", "password123");
        assertEquals(403, get("/api/laporan", zk).status());
        assertEquals(403, get("/api/staff", zk).status());
        assertEquals(200, get("/api/kandang", zk).status());
        assertEquals(200, get("/api/laporan", admin).status());

        // username ganda
        Res dobel = post("/api/staff", admin, Map.of("nama", "X", "username", "zk-rbac", "password", "password123",
                "role", "ZOOKEEPER"));
        assertEquals(409, dobel.status());
        // validasi
        assertEquals(400, post("/api/staff", admin, Map.of("nama", "X", "username", "ab", "password", "1",
                "role", "ZOOKEEPER")).status());
    }

    @Test
    void kandangHewanDanKapasitas() {
        String admin = login("admin", "admin12345");
        buatStaff(admin, "ZOOKEEPER", "zk-kandang");
        String zk = login("zk-kandang", "password123");

        Res kandang = post("/api/kandang", zk, Map.of("zona", "Reptil", "kapasitasMaks", 1, "statusKebersihan", "BERSIH"));
        assertEquals(201, kandang.status());
        long idKandang = kandang.id();

        Res h1 = post("/api/hewan", zk, Map.of("idKandang", idKandang, "namaHewan", "Komodo", "spesies", "Varanus",
                "umur", 8));
        assertEquals(201, h1.status());
        assertEquals("SEHAT", h1.map().get("statusKesehatan"));

        Res h2 = post("/api/hewan", zk, Map.of("idKandang", idKandang, "namaHewan", "Iguana", "spesies", "Iguana",
                "umur", 2));
        assertEquals(409, h2.status());

        Res k = get("/api/kandang/" + idKandang, zk);
        assertEquals(1, ((Number) k.map().get("jumlahHewan")).intValue());
        assertEquals(0, ((Number) k.map().get("sisaKapasitas")).intValue());

        Res kapasitasKecil = put("/api/kandang/" + idKandang, zk,
                Map.of("zona", "Reptil", "kapasitasMaks", 1, "statusKebersihan", "KOTOR"));
        assertEquals(200, kapasitasKecil.status());
        assertEquals(404, get("/api/hewan/999999", zk).status());
    }

    @Test
    void pakanMemotongStokDanTransaksiDibatalkanBilaStokKurang() {
        String admin = login("admin", "admin12345");
        long idZk = buatStaff(admin, "ZOOKEEPER", "zk-pakan");
        buatStaff(admin, "STAFF_GUDANG", "gd-pakan");
        String zk = login("zk-pakan", "password123");
        String gd = login("gd-pakan", "password123");

        long pakan = post("/api/item-gudang", gd,
                Map.of("namaItem", "Daging", "jenisItem", "PAKAN", "jumlahStok", 10, "satuan", "kg")).id();
        long kandang = post("/api/kandang", zk, Map.of("zona", "Savana", "kapasitasMaks", 3, "statusKebersihan", "BERSIH")).id();
        long hewan = post("/api/hewan", zk, Map.of("idKandang", kandang, "namaHewan", "Simba", "spesies", "Singa",
                "umur", 5)).id();

        // hanya Staff Gudang yang mengelola stok
        assertEquals(403, post("/api/item-gudang/" + pakan + "/stok-masuk", zk, Map.of("jumlah", 1)).status());
        assertEquals(15, ((Number) post("/api/item-gudang/" + pakan + "/stok-masuk", gd, Map.of("jumlah", 5))
                .map().get("jumlahStok")).intValue());

        Res jadwal = post("/api/pemberian-pakan", zk, Map.of("idHewan", hewan, "idItem", pakan, "idStaff", idZk,
                "waktuPakan", "2026-12-08T10:00:00", "jumlahPakan", 4));
        assertEquals(201, jadwal.status());
        assertEquals("TERJADWAL", jadwal.map().get("status"));
        assertEquals(15, stok(gd, pakan));

        assertEquals(200, post("/api/pemberian-pakan/" + jadwal.id() + "/selesai", zk, null).status());
        assertEquals(11, stok(gd, pakan));
        // tidak bisa diselesaikan dua kali, stok tidak berubah
        assertEquals(409, post("/api/pemberian-pakan/" + jadwal.id() + "/selesai", zk, null).status());
        assertEquals(11, stok(gd, pakan));

        // stok kurang -> 409 dan stok tetap
        Res besar = post("/api/pemberian-pakan", zk, Map.of("idHewan", hewan, "idItem", pakan, "idStaff", idZk,
                "waktuPakan", "2026-12-08T16:00:00", "jumlahPakan", 100));
        assertEquals(409, post("/api/pemberian-pakan/" + besar.id() + "/selesai", zk, null).status());
        assertEquals(11, stok(gd, pakan));

        // log: stok awal (MASUK 10), tambah (MASUK 5), pakan (KELUAR 4)
        List<Map<String, Object>> log = get("/api/item-gudang/" + pakan + "/log", gd).list();
        assertEquals(3, log.size());

        // staff pemberi harus Zookeeper, item harus pakan
        long obat = post("/api/item-gudang", gd,
                Map.of("namaItem", "Vitamin", "jenisItem", "OBAT", "jumlahStok", 5, "satuan", "botol")).id();
        assertEquals(409, post("/api/pemberian-pakan", zk, Map.of("idHewan", hewan, "idItem", obat, "idStaff", idZk,
                "waktuPakan", "2026-12-08T10:00:00", "jumlahPakan", 1)).status());
    }

    @Test
    void rekamMedisMemotongStokObatDanRollbackBilaKurang() {
        String admin = login("admin", "admin12345");
        buatStaff(admin, "ZOOKEEPER", "zk-medis");
        buatStaff(admin, "DOKTER_HEWAN", "drh-medis");
        buatStaff(admin, "STAFF_GUDANG", "gd-medis");
        String zk = login("zk-medis", "password123");
        String drh = login("drh-medis", "password123");
        String gd = login("gd-medis", "password123");

        long obat = post("/api/item-gudang", gd,
                Map.of("namaItem", "Amoxicillin", "jenisItem", "OBAT", "jumlahStok", 5, "satuan", "strip")).id();
        long kandang = post("/api/kandang", zk, Map.of("zona", "Hutan", "kapasitasMaks", 2, "statusKebersihan", "BERSIH")).id();
        long hewan = post("/api/hewan", zk, Map.of("idKandang", kandang, "namaHewan", "Rimba", "spesies", "Harimau",
                "umur", 6)).id();

        // hanya dokter
        assertEquals(403, post("/api/rekam-medis", zk, Map.of("idHewan", hewan, "diagnosis", "x", "tindakan", "y")).status());

        Res ok = post("/api/rekam-medis", drh, Map.of("idHewan", hewan, "diagnosis", "Infeksi", "tindakan", "Antibiotik",
                "statusKesehatanBaru", "SAKIT",
                "obat", List.of(Map.of("idItem", obat, "dosis", "2x sehari", "jumlahObat", 2))));
        assertEquals(201, ok.status());
        assertEquals(1, ((List<?>) ok.map().get("obat")).size());
        assertEquals(3, stok(gd, obat));
        assertEquals("SAKIT", get("/api/hewan/" + hewan, zk).map().get("statusKesehatan"));

        // obat melebihi stok: seluruh rekam medis dibatalkan
        Res gagal = post("/api/rekam-medis", drh, Map.of("idHewan", hewan, "diagnosis", "Lanjut", "tindakan", "Obat",
                "obat", List.of(Map.of("idItem", obat, "dosis", "3x", "jumlahObat", 99))));
        assertEquals(409, gagal.status());
        assertEquals(3, stok(gd, obat));
        assertEquals(1, get("/api/rekam-medis?idHewan=" + hewan, drh).list().size());

        // item pakan tidak boleh dipakai sebagai obat
        long pakan = post("/api/item-gudang", gd,
                Map.of("namaItem", "Daging", "jenisItem", "PAKAN", "jumlahStok", 5, "satuan", "kg")).id();
        assertEquals(409, post("/api/rekam-medis", drh, Map.of("idHewan", hewan, "diagnosis", "z", "tindakan", "z",
                "obat", List.of(Map.of("idItem", pakan, "dosis", "1", "jumlahObat", 1)))).status());
        assertEquals(1, get("/api/rekam-medis?idHewan=" + hewan, drh).list().size());
    }

    @Test
    void tiketLaporanDanPembatalan() {
        String admin = login("admin", "admin12345");
        long jenis = post("/api/jenis-tiket", admin,
                Map.of("namaKategori", "Dewasa", "hargaTiket", 50000, "keterangan", "Umum")).id();

        Res t1 = post("/api/transaksi-tiket", admin, Map.of("idJenisTiket", jenis, "kodeQr", "QR-FLOW-1"));
        assertEquals(201, t1.status());
        assertEquals("TERPAKAI", t1.map().get("statusTiket"));
        assertNotNull(t1.map().get("waktuScan"));

        // kode QR sama tidak boleh dipindai dua kali
        assertEquals(409, post("/api/transaksi-tiket", admin, Map.of("idJenisTiket", jenis, "kodeQr", "QR-FLOW-1")).status());
        assertEquals(201, post("/api/transaksi-tiket", admin, Map.of("idJenisTiket", jenis, "kodeQr", "QR-FLOW-2")).status());

        Map<String, Object> laporan = get("/api/laporan", admin).map();
        assertTrue(((Number) laporan.get("jumlahPengunjung")).longValue() >= 2);
        double totalSebelum = ((Number) laporan.get("totalPendapatan")).doubleValue();
        assertTrue(totalSebelum >= 100000);

        // batalkan satu tiket: pendapatan turun 50000, dan tidak bisa dibatalkan dua kali
        assertEquals(200, post("/api/transaksi-tiket/" + t1.id() + "/batal", admin, null).status());
        assertEquals(409, post("/api/transaksi-tiket/" + t1.id() + "/batal", admin, null).status());
        double totalSesudah = ((Number) get("/api/laporan", admin).map().get("totalPendapatan")).doubleValue();
        assertEquals(totalSebelum - 50000, totalSesudah, 0.001);

        // perubahan tarif tidak mengubah harga transaksi lama
        assertEquals(200, put("/api/jenis-tiket/" + jenis, admin,
                Map.of("namaKategori", "Dewasa", "hargaTiket", 70000, "keterangan", "Naik")).status());
        double totalTarifBaru = ((Number) get("/api/laporan", admin).map().get("totalPendapatan")).doubleValue();
        assertEquals(totalSesudah, totalTarifBaru, 0.001);

        assertEquals(400, get("/api/laporan?dari=2026-12-10&sampai=2026-12-01", admin).status());
    }

    @Test
    void jadwalStaffHanyaUntukZookeeperDanTidakBolehGanda() {
        String admin = login("admin", "admin12345");
        long zk = buatStaff(admin, "ZOOKEEPER", "zk-jadwal");
        long drh = buatStaff(admin, "DOKTER_HEWAN", "drh-jadwal");
        long kandang = post("/api/kandang", admin, Map.of("zona", "Burung", "kapasitasMaks", 5, "statusKebersihan", "BERSIH")).id();

        Map<String, Object> body = Map.of("idStaff", zk, "idKandang", kandang, "tanggal", "2026-12-09", "shift", "PAGI");
        assertEquals(201, post("/api/jadwal-staff", admin, body).status());
        assertEquals(409, post("/api/jadwal-staff", admin, body).status());
        assertEquals(409, post("/api/jadwal-staff", admin,
                Map.of("idStaff", drh, "idKandang", kandang, "tanggal", "2026-12-09", "shift", "PAGI")).status());
        assertEquals(1, get("/api/jadwal-staff?idStaff=" + zk, admin).list().size());
    }
}
