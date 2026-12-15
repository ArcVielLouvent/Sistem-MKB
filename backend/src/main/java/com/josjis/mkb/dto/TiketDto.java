package com.josjis.mkb.dto;

import com.josjis.mkb.domain.AuditLog;
import com.josjis.mkb.domain.JenisTiket;
import com.josjis.mkb.domain.TransaksiTiket;
import com.josjis.mkb.domain.enums.StatusTiket;
import com.josjis.mkb.service.TiketService;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class TiketDto {

    private TiketDto() {
    }

    public record JenisReq(@NotBlank @Size(max = 100) String namaKategori, @NotNull @DecimalMin("0") BigDecimal hargaTiket) {
    }

    public record JenisUpdate(@NotBlank @Size(max = 100) String namaKategori, @NotNull @DecimalMin("0") BigDecimal hargaTiket,
            boolean aktif) {
    }

    public record JenisRes(Long id, String namaKategori, BigDecimal hargaTiket, boolean aktif) {
        public static JenisRes from(JenisTiket j) {
            return new JenisRes(j.getId(), j.getNamaKategori(), j.getHargaTiket(), j.isAktif());
        }
    }

    public record CatatReq(@NotNull Long idJenisTiket, @NotBlank @Size(max = 100) String kodeQr) {
    }

    public record TransaksiRes(Long id, Long idJenisTiket, String namaKategori, String kodeQr, Instant waktuScan,
            StatusTiket statusTiket, BigDecimal hargaSatuan, String namaStaff) {
        public static TransaksiRes from(TransaksiTiket t) {
            return new TransaksiRes(t.getId(), t.getJenisTiket().getId(), t.getJenisTiket().getNamaKategori(), t.getKodeQr(),
                    t.getWaktuScan(), t.getStatusTiket(), t.getHargaSatuan(), t.getStaff().getNama());
        }
    }

    public record LaporanRes(LocalDate dari, LocalDate sampai, long totalPengunjung, BigDecimal totalPendapatan,
            List<TiketService.BarisLaporan> perKategori, long hewanAktif, long jumlahKandang, long itemStokMenipis,
            long permintaanMenunggu) {
        public static LaporanRes from(TiketService.Laporan l) {
            return new LaporanRes(l.dari(), l.sampai(), l.totalPengunjung(), l.totalPendapatan(), l.perKategori(),
                    l.hewanAktif(), l.jumlahKandang(), l.itemStokMenipis(), l.permintaanMenunggu());
        }
    }

    public record AuditRes(Long id, Long idStaff, String namaStaff, String aksi, String entitas, Long idEntitas, Instant waktu) {
        public static AuditRes from(AuditLog a) {
            return new AuditRes(a.getId(), a.getStaff() == null ? null : a.getStaff().getId(),
                    a.getStaff() == null ? "sistem" : a.getStaff().getNama(), a.getAksi(), a.getEntitas(), a.getIdEntitas(), a.getWaktu());
        }
    }
}
