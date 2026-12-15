package com.josjis.mkb.dto;

import com.josjis.mkb.domain.JadwalPeriksa;
import com.josjis.mkb.domain.PemakaianObat;
import com.josjis.mkb.domain.RekamMedis;
import com.josjis.mkb.domain.Vaksinasi;
import com.josjis.mkb.domain.enums.JenisPemeriksaan;
import com.josjis.mkb.domain.enums.StatusJadwalPeriksa;
import com.josjis.mkb.domain.enums.StatusKesehatan;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class KesehatanDto {

    private KesehatanDto() {
    }

    public record JadwalReq(@NotNull Long idHewan, @NotNull LocalDate tanggal, @NotNull JenisPemeriksaan jenis) {
    }

    public record JadwalRes(Long id, Long idHewan, String namaHewan, Long idDokter, String namaDokter, LocalDate tanggal,
            JenisPemeriksaan jenis, StatusJadwalPeriksa status) {
        public static JadwalRes from(JadwalPeriksa j) {
            return new JadwalRes(j.getId(), j.getHewan().getId(), j.getHewan().getNamaHewan(), j.getDokter().getId(),
                    j.getDokter().getNama(), j.getTanggal(), j.getJenis(), j.getStatus());
        }
    }

    public record ObatReq(@NotNull Long idItem, @NotBlank String dosis, @NotNull @DecimalMin("0.01") BigDecimal jumlah) {
    }

    public record RekamReq(@NotNull Long idHewan, Long idJadwal, @NotNull JenisPemeriksaan jenis, @NotBlank String diagnosis,
            @NotBlank String tindakan, String namaVaksin, StatusKesehatan statusBaru, @Valid List<ObatReq> obat) {
    }

    public record ObatRes(Long idItem, String namaItem, String dosis, BigDecimal jumlah) {
        public static ObatRes from(PemakaianObat p) {
            return new ObatRes(p.getItem().getId(), p.getItem().getNamaItem(), p.getDosis(), p.getJumlah());
        }
    }

    public record RekamRes(Long id, Long idHewan, String namaHewan, Long idDokter, String namaDokter, LocalDate tanggal,
            String jenis, String diagnosis, String tindakan, String namaVaksin, String ringkasan, List<ObatRes> obat,
            StatusKesehatan statusHewan, boolean sarankanKarantina) {
        public static RekamRes from(RekamMedis r, boolean sarankanKarantina) {
            return new RekamRes(r.getId(), r.getHewan().getId(), r.getHewan().getNamaHewan(), r.getDokter().getId(),
                    r.getDokter().getNama(), r.getTanggal(), r.getJenis(), r.getDiagnosis(), r.getTindakan(),
                    r instanceof Vaksinasi v ? v.getNamaVaksin() : null, r.ringkasan(),
                    r.getPemakaianObat().stream().map(ObatRes::from).toList(), r.getHewan().getStatusKesehatan(),
                    sarankanKarantina);
        }
    }
}
