package com.josjis.mkb.dto;

import com.josjis.mkb.domain.*;
import com.josjis.mkb.domain.enums.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public final class TiketDto {

    private TiketDto() {
    }

    public record JenisRequest(@NotBlank @Size(max = 50) String namaKategori,
            @NotNull @DecimalMin("0") @Digits(integer = 10, fraction = 2) BigDecimal hargaTiket,
            @Size(max = 255) String keterangan) {
    }

    public record JenisResponse(Long id, String namaKategori, BigDecimal hargaTiket, String keterangan) {
        public static JenisResponse from(JenisTiket j) {
            return new JenisResponse(j.getId(), j.getNamaKategori(), j.getHargaTiket(), j.getKeterangan());
        }
    }

    /** Mencatat satu tiket fisik yang dipindai di loket/gerbang. Staf pencatat diambil dari token. */
    public record CatatRequest(@NotNull Long idJenisTiket, @NotBlank @Size(max = 100) String kodeQr) {
    }

    public record TransaksiResponse(Long id, String kodeQr, Long idJenisTiket, String namaKategori, Long idStaff,
            LocalDateTime waktuScan, StatusTiket statusTiket, BigDecimal hargaSatuan) {
        public static TransaksiResponse from(TransaksiTiket t) {
            return new TransaksiResponse(t.getId(), t.getKodeQr(), t.getJenisTiket().getId(),
                    t.getJenisTiket().getNamaKategori(), t.getStaff().getId(), t.getWaktuScan(), t.getStatusTiket(),
                    t.getHargaSatuan());
        }
    }
}
