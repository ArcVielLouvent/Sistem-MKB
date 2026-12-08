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

public final class RekamMedisDto {

    private RekamMedisDto() {
    }

    public record ObatRequest(@NotNull Long idItem, @NotBlank @Size(max = 100) String dosis, @Min(1) int jumlahObat) {
    }

    /** tanggalPeriksa default hari ini; statusKesehatanBaru (opsional) memperbarui status hewan. */
    public record Request(@NotNull Long idHewan, LocalDate tanggalPeriksa,
            @NotBlank @Size(max = 255) String diagnosis, @NotBlank @Size(max = 255) String tindakan,
            @Size(max = 30) String statusKesehatanBaru, @Valid List<ObatRequest> obat) {
    }

    public record ObatResponse(Long id, Long idItem, String namaItem, String dosis, int jumlahObat) {
        public static ObatResponse from(PenggunaanObat o) {
            return new ObatResponse(o.getId(), o.getItem().getId(), o.getItem().getNamaItem(), o.getDosis(),
                    o.getJumlahObat());
        }
    }

    public record Response(Long id, Long idHewan, String namaHewan, Long idStaff, String namaDokter,
            LocalDate tanggalPeriksa, String diagnosis, String tindakan, List<ObatResponse> obat) {
        public static Response from(RekamMedis r) {
            return new Response(r.getId(), r.getHewan().getId(), r.getHewan().getNamaHewan(), r.getStaff().getId(),
                    r.getStaff().getNama(), r.getTanggalPeriksa(), r.getDiagnosis(), r.getTindakan(),
                    r.getDaftarObat().stream().map(ObatResponse::from).toList());
        }
    }
}
