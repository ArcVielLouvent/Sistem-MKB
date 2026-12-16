package com.josjis.mkb.config;

import com.josjis.mkb.domain.Hewan;
import com.josjis.mkb.domain.ItemGudang;
import com.josjis.mkb.domain.JadwalJaga;
import com.josjis.mkb.domain.JadwalPeriksa;
import com.josjis.mkb.domain.JenisTiket;
import com.josjis.mkb.domain.Kandang;
import com.josjis.mkb.domain.Pengadaan;
import com.josjis.mkb.domain.Permintaan;
import com.josjis.mkb.domain.Spesies;
import com.josjis.mkb.domain.Staff;
import com.josjis.mkb.domain.StokOpname;
import com.josjis.mkb.domain.TugasMakan;
import com.josjis.mkb.domain.TukarShift;
import com.josjis.mkb.domain.enums.JenisItem;
import com.josjis.mkb.domain.enums.JenisPemeriksaan;
import com.josjis.mkb.domain.enums.KondisiKebersihan;
import com.josjis.mkb.domain.enums.RoleStaff;
import com.josjis.mkb.domain.enums.Shift;
import com.josjis.mkb.domain.enums.StatusKesehatan;
import com.josjis.mkb.domain.enums.TipeKandang;
import com.josjis.mkb.service.GudangService;
import com.josjis.mkb.service.HewanService;
import com.josjis.mkb.service.KandangService;
import com.josjis.mkb.service.KesehatanService;
import com.josjis.mkb.service.PakanService;
import com.josjis.mkb.service.PengadaanService;
import com.josjis.mkb.service.PenjadwalanService;
import com.josjis.mkb.service.PenugasanService;
import com.josjis.mkb.service.PermintaanService;
import com.josjis.mkb.service.SpesiesService;
import com.josjis.mkb.service.StaffService;
import com.josjis.mkb.service.TiketService;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Mengisi data awal saat tabel staff masih kosong.
 * - app.seed.demo=true (profil dev / H2 lokal): akun contoh semua peran (password "password123") + data dummy lengkap di semua modul.
 * - selain itu: hanya satu Admin. Dari ADMIN_USERNAME/ADMIN_PASSWORD bila diisi, bila tidak password acak dicetak sekali di log.
 */
@Component
public class DataAwalSeeder implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DataAwalSeeder.class);
    private static final String PASSWORD_DEMO = "password123";

    private final StaffService staffService;
    private final SpesiesService spesiesService;
    private final KandangService kandangService;
    private final HewanService hewanService;
    private final GudangService gudangService;
    private final TiketService tiketService;
    private final PenugasanService penugasanService;
    private final PakanService pakanService;
    private final PenjadwalanService penjadwalanService;
    private final KesehatanService kesehatanService;
    private final PermintaanService permintaanService;
    private final PengadaanService pengadaanService;
    private final boolean demo;
    private final String adminUsername;
    private final String adminPassword;

    public DataAwalSeeder(StaffService staffService, SpesiesService spesiesService, KandangService kandangService,
            HewanService hewanService, GudangService gudangService, TiketService tiketService,
            PenugasanService penugasanService, PakanService pakanService, PenjadwalanService penjadwalanService,
            KesehatanService kesehatanService, PermintaanService permintaanService, PengadaanService pengadaanService,
            @Value("${app.seed.demo:false}") boolean demo,
            @Value("${app.seed.admin-username:}") String adminUsername,
            @Value("${app.seed.admin-password:}") String adminPassword) {
        this.staffService = staffService;
        this.spesiesService = spesiesService;
        this.kandangService = kandangService;
        this.hewanService = hewanService;
        this.gudangService = gudangService;
        this.tiketService = tiketService;
        this.penugasanService = penugasanService;
        this.pakanService = pakanService;
        this.penjadwalanService = penjadwalanService;
        this.kesehatanService = kesehatanService;
        this.permintaanService = permintaanService;
        this.pengadaanService = pengadaanService;
        this.demo = demo;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (staffService.jumlah() > 0) {
            return;
        }
        if (demo) {
            isiDemo();
        } else {
            buatAdminAwal();
        }
    }

    private void buatAdminAwal() throws Exception {
        String user = adminUsername.isBlank() ? "admin" : adminUsername;
        String pass = adminPassword;
        boolean acak = pass.isBlank();
        if (acak) {
            String abjad = "abcdefghijkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789";
            SecureRandom r = new SecureRandom();
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 16; i++) {
                sb.append(abjad.charAt(r.nextInt(abjad.length())));
            }
            pass = sb.toString();
        }
        staffService.buat(RoleStaff.ADMIN, "Administrator", user, pass, null);
        if (acak) {
            LOG.warn("Akun admin awal dibuat. username='{}' password='{}' (hanya ditampilkan sekali, segera ganti)", user, pass);
        } else {
            LOG.info("Akun admin awal '{}' dibuat", user);
        }
    }

    private void isiDemo() throws Exception {
        LocalDate hariIni = LocalDate.now();

        // 1. Akun staf (6 akun demo utama + 2 staf tambahan)
        Staff admin = staffService.buat(RoleStaff.ADMIN, "Admin Demo", "admin", PASSWORD_DEMO, null);
        Long a = admin.getId();
        Staff koordinator = staffService.buat(RoleStaff.KOORDINATOR_ZOOKEEPER, "Koordinator Demo", "koordinator", PASSWORD_DEMO, a);
        Staff zookeeper = staffService.buat(RoleStaff.ZOOKEEPER, "Zookeeper Demo", "zookeeper", PASSWORD_DEMO, a);
        Staff zookeeper2 = staffService.buat(RoleStaff.ZOOKEEPER, "Budi Santoso", "zookeeper2", PASSWORD_DEMO, a);
        Staff dokter = staffService.buat(RoleStaff.DOKTER_HEWAN, "Dokter Demo", "dokter", PASSWORD_DEMO, a);
        Staff dokter2 = staffService.buat(RoleStaff.DOKTER_HEWAN, "drh. Sinta Dewi", "dokter2", PASSWORD_DEMO, a);
        Staff gudang = staffService.buat(RoleStaff.STAF_GUDANG, "Staf Gudang Demo", "gudang", PASSWORD_DEMO, a);
        Staff kepala = staffService.buat(RoleStaff.KEPALA_GUDANG, "Kepala Gudang Demo", "kepala", PASSWORD_DEMO, a);

        Long k = koordinator.getId();
        Long z1 = zookeeper.getId();
        Long z2 = zookeeper2.getId();
        Long d1 = dokter.getId();
        Long d2 = dokter2.getId();
        Long g = gudang.getId();
        Long kg = kepala.getId();

        // 2. Spesies & spesialisasi dokter
        Spesies singa = spesiesService.buat("Singa", "Mamalia", "Daging", a);
        Spesies gajah = spesiesService.buat("Gajah Sumatera", "Mamalia", "Tumbuhan", a);
        Spesies harimau = spesiesService.buat("Harimau Benggala", "Mamalia", "Daging", a);
        Spesies komodo = spesiesService.buat("Komodo", "Reptil", "Daging", a);
        Spesies elang = spesiesService.buat("Elang Jawa", "Aves", "Daging", a);

        staffService.aturSpesialisasi(d1, List.of(singa.getId(), gajah.getId(), harimau.getId()), a);
        staffService.aturSpesialisasi(d2, List.of(komodo.getId(), elang.getId(), singa.getId()), a);

        // 3. Kandang (reguler & karantina) + catatan kebersihan
        Kandang kSinga = kandangService.buat("SGA-01", "Savana", 4, TipeKandang.REGULER, singa.getId(), k);
        kandangService.buat("SGA-Q1", "Klinik", 2, TipeKandang.KARANTINA, singa.getId(), k);
        Kandang kGajah = kandangService.buat("GJH-01", "Hutan Tropis", 3, TipeKandang.REGULER, gajah.getId(), k);
        Kandang kHarimau = kandangService.buat("HRM-01", "Rimbo", 3, TipeKandang.REGULER, harimau.getId(), k);
        Kandang kHarimauQ = kandangService.buat("HRM-Q1", "Klinik", 1, TipeKandang.KARANTINA, harimau.getId(), k);
        Kandang kKomodo = kandangService.buat("KMD-01", "Reptilia", 3, TipeKandang.REGULER, komodo.getId(), k);
        Kandang kElang = kandangService.buat("ELG-01", "Aviari", 4, TipeKandang.REGULER, elang.getId(), k);

        kandangService.catatKebersihan(kSinga.getId(), KondisiKebersihan.BERSIH, z1);
        kandangService.catatKebersihan(kGajah.getId(), KondisiKebersihan.KOTOR, z1);
        kandangService.catatKebersihan(kHarimau.getId(), KondisiKebersihan.BERSIH, z2);
        kandangService.catatKebersihan(kKomodo.getId(), KondisiKebersihan.BERSIH, z2);

        // 4. Penugasan area zookeeper
        penugasanService.buat(z1, singa.getId(), null, k);
        penugasanService.buat(z1, gajah.getId(), null, k);
        penugasanService.buat(z2, harimau.getId(), null, k);
        penugasanService.buat(z2, null, kKomodo.getId(), k);
        penugasanService.buat(z2, elang.getId(), null, k);

        // 5. Hewan & kondisi harian
        Hewan simba = hewanService.daftarkan(singa.getId(), kSinga.getId(), "Simba", 5, z1);
        Hewan nala = hewanService.daftarkan(singa.getId(), kSinga.getId(), "Nala", 4, z1);
        Hewan dumbo = hewanService.daftarkan(gajah.getId(), kGajah.getId(), "Dumbo", 12, z1);
        hewanService.daftarkan(gajah.getId(), kGajah.getId(), "Rani", 9, z1);
        Hewan raja = hewanService.daftarkan(harimau.getId(), kHarimau.getId(), "Raja", 6, z2);
        Hewan draco = hewanService.daftarkan(komodo.getId(), kKomodo.getId(), "Draco", 8, z2);
        hewanService.daftarkan(elang.getId(), kElang.getId(), "Garuda", 3, z2);

        hewanService.catatKondisi(simba.getId(), hariIni, "Baik", "Aktif bermain di area terbuka", z1);
        hewanService.catatKondisi(nala.getId(), hariIni, "Menurun", "Lebih sering berbaring, perlu pantauan", z1);
        hewanService.catatKondisi(dumbo.getId(), hariIni, "Sangat baik", "Tenang dan responsif saat dimandikan", z1);
        hewanService.catatKondisi(raja.getId(), hariIni, "Kurang", "Lesu dan bersin-bersin", z2);

        // 6. Item gudang (termasuk 2 item dengan stok menipis)
        ItemGudang daging = gudangService.buat(JenisItem.PAKAN, "Daging Sapi", "kg",
                new BigDecimal("120"), new BigDecimal("25"), null, g);
        ItemGudang rumput = gudangService.buat(JenisItem.PAKAN, "Rumput Gajah & Buah", "kg",
                new BigDecimal("200"), new BigDecimal("40"), null, g);
        ItemGudang ayam = gudangService.buat(JenisItem.PAKAN, "Daging Ayam Utuh", "kg",
                new BigDecimal("15"), new BigDecimal("20"), null, g);
        ItemGudang antibiotik = gudangService.buat(JenisItem.OBAT, "Antibiotik Spektrum Luas", "botol",
                new BigDecimal("40"), new BigDecimal("10"), hariIni.plusYears(1), g);
        ItemGudang vaksinRabies = gudangService.buat(JenisItem.OBAT, "Vaksin Rabies", "dosis",
                new BigDecimal("25"), new BigDecimal("8"), hariIni.plusMonths(10), g);
        ItemGudang vitamin = gudangService.buat(JenisItem.OBAT, "Vitamin & Elektrolit", "botol",
                new BigDecimal("4"), new BigDecimal("10"), hariIni.plusMonths(8), g);

        // 7. Template makan & tugas makan harian (sebagian sudah selesai, sebagian terjadwal)
        pakanService.buatTemplate(singa.getId(), daging.getId(), LocalTime.of(8, 0), new BigDecimal("5"), k);
        pakanService.buatTemplate(singa.getId(), daging.getId(), LocalTime.of(16, 0), new BigDecimal("4"), k);
        pakanService.buatTemplate(gajah.getId(), rumput.getId(), LocalTime.of(9, 0), new BigDecimal("25"), k);
        pakanService.buatTemplate(harimau.getId(), daging.getId(), LocalTime.of(8, 30), new BigDecimal("6"), k);
        pakanService.buatTemplate(komodo.getId(), ayam.getId(), LocalTime.of(10, 0), new BigDecimal("2"), k);
        pakanService.buatTemplate(elang.getId(), ayam.getId(), LocalTime.of(9, 30), new BigDecimal("0.80"), k);

        pakanService.generateHarian(hariIni, k);
        List<TugasMakan> tugasZ1 = pakanService.tugasHari(hariIni, z1);
        if (!tugasZ1.isEmpty()) {
            TugasMakan t0 = tugasZ1.get(0);
            pakanService.beri(t0.getId(), t0.getJumlahRencana(), new BigDecimal("0.50"), z1);
        }
        if (tugasZ1.size() > 1) {
            TugasMakan t1 = tugasZ1.get(1);
            pakanService.beri(t1.getId(), t1.getJumlahRencana(), BigDecimal.ZERO, z1);
        }

        // 8. Jadwal jaga & tukar shift (1 disetujui, 1 menunggu)
        JadwalJaga jZ1Pagi = penjadwalanService.susun(k, z1, hariIni, Shift.PAGI);
        penjadwalanService.susun(k, z2, hariIni, Shift.SIANG);
        JadwalJaga jZ1Besok = penjadwalanService.susun(k, z1, hariIni.plusDays(1), Shift.PAGI);
        penjadwalanService.susun(k, z2, hariIni.plusDays(1), Shift.SIANG);
        penjadwalanService.susun(a, d1, hariIni, Shift.PAGI);
        penjadwalanService.susun(a, d2, hariIni.plusDays(1), Shift.SIANG);

        TukarShift tsDisetujui = penjadwalanService.ajukanTukar(jZ1Pagi.getId(), z1);
        penjadwalanService.putuskanTukar(tsDisetujui.getId(), true, k);
        penjadwalanService.ajukanTukar(jZ1Besok.getId(), z1);

        // 9. Kesehatan: pemeriksaan + pemakaian obat + karantina, vaksinasi, dan jadwal periksa mendatang
        JadwalPeriksa jpRaja = kesehatanService.jadwalkan(raja.getId(), hariIni, JenisPemeriksaan.PERIKSA, d1);
        kesehatanService.catatRekam(raja.getId(), jpRaja.getId(), JenisPemeriksaan.PERIKSA,
                "Infeksi saluran pernapasan menular", "Isolasi dan terapi antibiotik 5 hari", null,
                StatusKesehatan.MENULAR,
                List.of(new KesehatanService.PemakaianReq(antibiotik.getId(), "2x sehari 5 ml", new BigDecimal("2"))), d1);
        hewanService.pindah(raja.getId(), kHarimauQ.getId(), "Isolasi infeksi pernapasan menular", d1);

        JadwalPeriksa jpSimba = kesehatanService.jadwalkan(simba.getId(), hariIni, JenisPemeriksaan.VAKSIN, d1);
        kesehatanService.catatRekam(simba.getId(), jpSimba.getId(), JenisPemeriksaan.VAKSIN,
                "Vaksinasi tahunan rutin", "Injeksi subkutan", "Rabies Booster 2026",
                StatusKesehatan.SEHAT,
                List.of(new KesehatanService.PemakaianReq(vaksinRabies.getId(), "1 dosis tunggal", new BigDecimal("1"))), d1);

        kesehatanService.jadwalkan(nala.getId(), hariIni.plusDays(2), JenisPemeriksaan.PERIKSA, d1);
        kesehatanService.jadwalkan(draco.getId(), hariIni.plusDays(3), JenisPemeriksaan.PERIKSA, d2);

        // 10. Permintaan stok (berbagai status: SELESAI dengan pengembalian, DISETUJUI, DIAJUKAN)
        Permintaan pPakanSelesai = permintaanService.ajukan(JenisItem.PAKAN,
                List.of(new PermintaanService.BarisMinta(daging.getId(), new BigDecimal("20"))), z1);
        permintaanService.putuskan(pPakanSelesai.getId(), true, null, k);
        permintaanService.serahkan(pPakanSelesai.getId(), g);
        permintaanService.terima(pPakanSelesai.getId(), z1);
        permintaanService.kembalikan(pPakanSelesai.getId(), Map.of(daging.getId(), new BigDecimal("2")), z1);
        permintaanService.terimaKembali(pPakanSelesai.getId(), g);

        permintaanService.ajukan(JenisItem.PAKAN,
                List.of(new PermintaanService.BarisMinta(rumput.getId(), new BigDecimal("50"))), z1);

        Permintaan pObatSetuju = permintaanService.ajukan(JenisItem.OBAT,
                List.of(new PermintaanService.BarisMinta(antibiotik.getId(), new BigDecimal("5"))), d1);
        permintaanService.putuskan(pObatSetuju.getId(), true, null, kg);

        permintaanService.ajukan(JenisItem.OBAT,
                List.of(new PermintaanService.BarisMinta(vitamin.getId(), new BigDecimal("2"))), d2);

        // 11. Pengadaan (1 diterima, 1 menunggu) & stok opname (1 diperiksa dengan koreksi, 1 menunggu)
        Pengadaan adaanSelesai = pengadaanService.ajukan(
                List.of(new PengadaanService.BarisAdaan(rumput.getId(), new BigDecimal("30"))), g);
        pengadaanService.putuskan(adaanSelesai.getId(), true, kg);
        pengadaanService.terima(adaanSelesai.getId(), Map.of(rumput.getId(), new BigDecimal("30")), g);

        pengadaanService.ajukan(List.of(
                new PengadaanService.BarisAdaan(ayam.getId(), new BigDecimal("40")),
                new PengadaanService.BarisAdaan(vitamin.getId(), new BigDecimal("20"))), g);

        StokOpname opSelesai = pengadaanService.hitung(List.of(
                new PengadaanService.BarisAdaan(antibiotik.getId(), new BigDecimal("38")),
                new PengadaanService.BarisAdaan(vaksinRabies.getId(), new BigDecimal("25"))), g);
        pengadaanService.periksa(opSelesai.getId(), Map.of(antibiotik.getId(), "2 botol pecah saat penyimpanan"), kg);

        pengadaanService.hitung(List.of(
                new PengadaanService.BarisAdaan(daging.getId(), new BigDecimal("100"))), g);

        // 12. Jenis tiket & transaksi loket (4 terpakai, 1 dibatalkan)
        JenisTiket tDewasa = tiketService.buatJenis("Dewasa", new BigDecimal("50000"), a);
        JenisTiket tAnak = tiketService.buatJenis("Anak", new BigDecimal("25000"), a);
        JenisTiket tRombongan = tiketService.buatJenis("Rombongan Pelajar", new BigDecimal("20000"), a);

        tiketService.catat(tDewasa.getId(), "MKB-DEMO-0001", a);
        tiketService.catat(tDewasa.getId(), "MKB-DEMO-0002", a);
        tiketService.catat(tAnak.getId(), "MKB-DEMO-0003", a);
        tiketService.catat(tRombongan.getId(), "MKB-DEMO-0004", a);
        var trxBatal = tiketService.catat(tDewasa.getId(), "MKB-DEMO-0005", a);
        tiketService.batalkan(trxBatal.getId(), a);

        LOG.info("Data dummy lengkap profil dev dimuat. Login: admin, koordinator, zookeeper, zookeeper2, dokter, dokter2, gudang, kepala (password '{}')",
                PASSWORD_DEMO);
    }
}
