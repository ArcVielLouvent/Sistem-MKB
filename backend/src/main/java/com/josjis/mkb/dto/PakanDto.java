package com.josjis.mkb.dto;

import com.josjis.mkb.domain.KondisiHewan;
import com.josjis.mkb.domain.TemplateMakan;
import com.josjis.mkb.domain.TugasMakan;
import com.josjis.mkb.domain.enums.StatusTugas;
import com.josjis.mkb.service.PakanService;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public final class PakanDto {

    private PakanDto() {
    }

    public record TemplateReq(@NotNull Long idSpesies, @NotNull Long idItem, @NotNull LocalTime jamMakan,
            @NotNull @DecimalMin("0.01") BigDecimal takaranPerEkor) {
    }

    public record TemplateUpdate(@NotNull Long idItem, @NotNull LocalTime jamMakan,
            @NotNull @DecimalMin("0.01") BigDecimal takaranPerEkor) {
    }

    public record TemplateRes(Long id, Long idSpesies, String namaSpesies, Long idItem, String namaItem, LocalTime jamMakan,
            BigDecimal takaranPerEkor) {
        public static TemplateRes from(TemplateMakan t) {
            return new TemplateRes(t.getId(), t.getSpesies().getId(), t.getSpesies().getNamaSpesies(), t.getItem().getId(),
                    t.getItem().getNamaItem(), t.getJamMakan(), t.getTakaranPerEkor());
        }
    }

    public record BeriReq(@NotNull @DecimalMin("0") BigDecimal jumlahDiberikan, @NotNull @DecimalMin("0") BigDecimal sisa) {
    }

    public record TugasRes(Long id, Long idHewan, String namaHewan, Long idTemplate, String namaItem, LocalDate tanggal,
            LocalTime jamMakan, BigDecimal jumlahRencana, BigDecimal jumlahDiberikan, BigDecimal sisa, StatusTugas status) {
        public static TugasRes from(TugasMakan t) {
            return new TugasRes(t.getId(), t.getHewan().getId(), t.getHewan().getNamaHewan(), t.getTemplate().getId(),
                    t.getTemplate().getItem().getNamaItem(), t.getTanggal(), t.getTemplate().getJamMakan(),
                    t.getJumlahRencana(), t.getJumlahDiberikan(), t.getSisa(), t.getStatus());
        }
    }

    public record GenerateRes(LocalDate tanggal, int tugasBaru) {
    }

    public record RingkasanRes(LocalDate tanggal, long totalTugas, long selesai, long belumSelesai, BigDecimal totalDiberikan,
            BigDecimal totalSisa, List<MasterDto.KondisiRes> kondisi) {
        public static RingkasanRes from(PakanService.Ringkasan r) {
            return new RingkasanRes(r.tanggal(), r.totalTugas(), r.selesai(), r.belumSelesai(), r.totalDiberikan(),
                    r.totalSisa(), r.kondisi().stream().map(MasterDto.KondisiRes::from).toList());
        }
    }
}
