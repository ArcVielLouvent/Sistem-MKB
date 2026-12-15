package com.josjis.mkb.config;

import com.josjis.mkb.domain.Spesies;
import com.josjis.mkb.domain.enums.JenisItem;
import com.josjis.mkb.domain.enums.RoleStaff;
import com.josjis.mkb.domain.enums.TipeKandang;
import com.josjis.mkb.service.GudangService;
import com.josjis.mkb.service.HewanService;
import com.josjis.mkb.service.KandangService;
import com.josjis.mkb.service.PakanService;
import com.josjis.mkb.service.PenugasanService;
import com.josjis.mkb.service.SpesiesService;
import com.josjis.mkb.service.StaffService;
import com.josjis.mkb.service.TiketService;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Mengisi data awal saat tabel staff masih kosong.
 * - app.seed.demo=true (profil dev): enam akun contoh (satu per peran, password "password123") + data master contoh.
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
    private final boolean demo;
    private final String adminUsername;
    private final String adminPassword;

    public DataAwalSeeder(StaffService staffService, SpesiesService spesiesService, KandangService kandangService,
            HewanService hewanService, GudangService gudangService, TiketService tiketService,
            PenugasanService penugasanService, PakanService pakanService, @Value("${app.seed.demo:false}") boolean demo,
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
        var admin = staffService.buat(RoleStaff.ADMIN, "Admin Demo", "admin", PASSWORD_DEMO, null);
        var koordinator = staffService.buat(RoleStaff.KOORDINATOR_ZOOKEEPER, "Koordinator Demo", "koordinator", PASSWORD_DEMO, null);
        var zookeeper = staffService.buat(RoleStaff.ZOOKEEPER, "Zookeeper Demo", "zookeeper", PASSWORD_DEMO, null);
        var dokter = staffService.buat(RoleStaff.DOKTER_HEWAN, "Dokter Demo", "dokter", PASSWORD_DEMO, null);
        staffService.buat(RoleStaff.STAF_GUDANG, "Staf Gudang Demo", "gudang", PASSWORD_DEMO, null);
        staffService.buat(RoleStaff.KEPALA_GUDANG, "Kepala Gudang Demo", "kepala", PASSWORD_DEMO, null);

        Long a = admin.getId();
        Spesies singa = spesiesService.buat("Singa", "Mamalia", "Daging", a);
        Spesies gajah = spesiesService.buat("Gajah", "Mamalia", "Tumbuhan", a);
        staffService.aturSpesialisasi(dokter.getId(), List.of(singa.getId(), gajah.getId()), a);

        Long k = koordinator.getId();
        var kSinga = kandangService.buat("SGA-01", "Savana", 3, TipeKandang.REGULER, singa.getId(), k);
        kandangService.buat("SGA-Q1", "Klinik", 1, TipeKandang.KARANTINA, singa.getId(), k);
        kandangService.buat("GJH-01", "Hutan", 2, TipeKandang.REGULER, gajah.getId(), k);
        penugasanService.buat(zookeeper.getId(), singa.getId(), null, k);

        var daging = gudangService.buat(JenisItem.PAKAN, "Daging sapi", "kg", new BigDecimal("100"), new BigDecimal("20"), null, a);
        gudangService.buat(JenisItem.OBAT, "Antibiotik", "botol", new BigDecimal("50"), new BigDecimal("10"),
                LocalDate.now().plusYears(1), a);
        pakanService.buatTemplate(singa.getId(), daging.getId(), LocalTime.of(8, 0), new BigDecimal("5"), k);

        hewanService.daftarkan(singa.getId(), kSinga.getId(), "Simba", 5, zookeeper.getId());
        tiketService.buatJenis("Dewasa", new BigDecimal("50000"), a);
        tiketService.buatJenis("Anak", new BigDecimal("25000"), a);
        LOG.info("Data contoh dimuat. Login: admin, koordinator, zookeeper, dokter, gudang, kepala (password '{}')", PASSWORD_DEMO);
    }
}
