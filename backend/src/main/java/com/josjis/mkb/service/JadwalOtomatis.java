package com.josjis.mkb.service;

import com.josjis.mkb.domain.ItemGudang;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Job terjadwal dari system flow: tugas makan harian (00:00) dan pemeriksaan stok menipis (tiap jam). */
@Component
public class JadwalOtomatis {

    private static final Logger LOG = LoggerFactory.getLogger(JadwalOtomatis.class);
    private static final String ZONA = "Asia/Jakarta";

    private final PakanService pakanService;
    private final GudangService gudangService;

    public JadwalOtomatis(PakanService pakanService, GudangService gudangService) {
        this.pakanService = pakanService;
        this.gudangService = gudangService;
    }

    @Scheduled(cron = "0 0 0 * * *", zone = ZONA)
    public void buatTugasMakanHarian() {
        int baru = pakanService.generateHarian(LocalDate.now(ZoneId.of(ZONA)), null);
        LOG.info("Tugas makan harian dibuat: {}", baru);
    }

    @Scheduled(cron = "0 0 * * * *", zone = ZONA)
    public void periksaStokMenipis() {
        List<ItemGudang> menipis = gudangService.menipis();
        if (!menipis.isEmpty()) {
            LOG.warn("Stok menipis: {}", menipis.stream().map(ItemGudang::getNamaItem).toList());
        }
    }
}
