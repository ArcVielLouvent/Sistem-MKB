package com.josjis.mkb.config;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.josjis.mkb.repository.AuditLogRepository;
import com.josjis.mkb.repository.HewanRepository;
import com.josjis.mkb.repository.ItemGudangRepository;
import com.josjis.mkb.repository.JadwalJagaRepository;
import com.josjis.mkb.repository.PengadaanRepository;
import com.josjis.mkb.repository.PermintaanRepository;
import com.josjis.mkb.repository.RekamMedisRepository;
import com.josjis.mkb.repository.StaffRepository;
import com.josjis.mkb.repository.StokOpnameRepository;
import com.josjis.mkb.repository.TransaksiTiketRepository;
import com.josjis.mkb.repository.TugasMakanRepository;
import com.josjis.mkb.repository.TukarShiftRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Memastikan data dummy profil dev (H2 in-memory) terisi lengkap tanpa error saat aplikasi menyala. */
@SpringBootTest(properties = {
        "app.seed.demo=true",
        "spring.datasource.url=jdbc:h2:mem:mkbdemoseed;MODE=PostgreSQL;DB_CLOSE_DELAY=-1"
})
@ActiveProfiles("test")
class DataAwalSeederTest {

    @Autowired private StaffRepository staffRepo;
    @Autowired private HewanRepository hewanRepo;
    @Autowired private ItemGudangRepository itemRepo;
    @Autowired private TugasMakanRepository tugasRepo;
    @Autowired private JadwalJagaRepository jadwalRepo;
    @Autowired private TukarShiftRepository tukarRepo;
    @Autowired private RekamMedisRepository rekamRepo;
    @Autowired private PermintaanRepository permintaanRepo;
    @Autowired private PengadaanRepository pengadaanRepo;
    @Autowired private StokOpnameRepository opnameRepo;
    @Autowired private TransaksiTiketRepository tiketRepo;
    @Autowired private AuditLogRepository auditRepo;

    @Test
    void dataDummyProfilDevTerisiDiSemuaModul() {
        assertTrue(staffRepo.count() >= 8);
        assertTrue(hewanRepo.count() >= 7);
        assertTrue(itemRepo.findMenipis().size() >= 2);
        assertTrue(tugasRepo.count() >= 9);
        assertTrue(jadwalRepo.count() >= 6);
        assertTrue(tukarRepo.count() >= 2);
        assertTrue(rekamRepo.count() >= 2);
        assertTrue(permintaanRepo.count() >= 4);
        assertTrue(pengadaanRepo.count() >= 2);
        assertTrue(opnameRepo.count() >= 2);
        assertTrue(tiketRepo.count() >= 5);
        assertTrue(auditRepo.count() > 0);
    }
}
