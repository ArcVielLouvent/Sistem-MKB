package com.josjis.mkb.service;

import com.josjis.mkb.domain.*;
import com.josjis.mkb.domain.enums.*;
import com.josjis.mkb.dto.*;
import com.josjis.mkb.exception.*;
import com.josjis.mkb.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Laporan keuangan & operasional untuk Admin (use case "Melihat Laporan Keuangan & Operasional"). */
@Service
@Transactional(readOnly = true)
public class LaporanService {

    static final String SEHAT = "SEHAT";

    private final TransaksiTiketRepository tiketRepo;
    private final HewanRepository hewanRepo;
    private final KandangRepository kandangRepo;
    private final ItemGudangRepository itemRepo;
    private final PemberianPakanRepository pakanRepo;

    public LaporanService(TransaksiTiketRepository tiketRepo, HewanRepository hewanRepo,
            KandangRepository kandangRepo, ItemGudangRepository itemRepo, PemberianPakanRepository pakanRepo) {
        this.tiketRepo = tiketRepo;
        this.hewanRepo = hewanRepo;
        this.kandangRepo = kandangRepo;
        this.itemRepo = itemRepo;
        this.pakanRepo = pakanRepo;
    }

    /** Rentang tanggal inklusif; default hari ini. */
    public LaporanDto.Ringkasan ringkasan(LocalDate dari, LocalDate sampai, int batasStok) {
        LocalDate awal = dari != null ? dari : LocalDate.now();
        LocalDate akhir = sampai != null ? sampai : awal;
        if (akhir.isBefore(awal)) {
            throw new IllegalArgumentException("Tanggal 'sampai' tidak boleh sebelum 'dari'");
        }
        LocalDateTime t1 = awal.atStartOfDay();
        LocalDateTime t2 = akhir.plusDays(1).atStartOfDay();

        BigDecimal total = tiketRepo.totalPendapatan(StatusTiket.TERPAKAI, t1, t2);
        long pengunjung = tiketRepo.jumlahPengunjung(StatusTiket.TERPAKAI, t1, t2);
        List<LaporanDto.PerJenis> perJenis = tiketRepo.rekapPerJenis(StatusTiket.TERPAKAI, t1, t2).stream()
                .map(r -> new LaporanDto.PerJenis((String) r[0], ((Number) r[1]).longValue(), (BigDecimal) r[2]))
                .toList();
        List<LaporanDto.StokMenipis> menipis = itemRepo.findByJumlahStokLessThanEqualOrderByJumlahStokAsc(batasStok)
                .stream()
                .map(i -> new LaporanDto.StokMenipis(i.getId(), i.getNamaItem(), i.getJenisItem(), i.getJumlahStok(),
                        i.getSatuan()))
                .toList();
        long pakanSelesai = pakanRepo.findByStatusOrderByWaktuPakanAsc(StatusPakan.SELESAI).stream()
                .filter(p -> p.getWaktuPakan() != null && !p.getWaktuPakan().isBefore(t1)
                        && p.getWaktuPakan().isBefore(t2))
                .count();

        return new LaporanDto.Ringkasan(awal, akhir, total, pengunjung, perJenis, hewanRepo.count(),
                hewanRepo.countByStatusKesehatanNot(SEHAT), kandangRepo.count(), pakanSelesai, batasStok, menipis);
    }
}
