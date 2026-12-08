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

public final class HewanDto {

    private HewanDto() {
    }

    /** statusKesehatan opsional; default SEHAT. */
    public record Request(@NotNull Long idKandang, @NotBlank @Size(max = 100) String namaHewan,
            @NotBlank @Size(max = 100) String spesies, @Min(0) int umur,
            @Size(max = 30) String statusKesehatan) {
    }

    public record Update(@NotBlank @Size(max = 100) String namaHewan, @NotBlank @Size(max = 100) String spesies,
            @Min(0) int umur) {
    }

    public record Pindah(@NotNull Long idKandang) {
    }

    public record Status(@NotBlank @Size(max = 30) String statusKesehatan) {
    }

    public record Response(Long id, Long idKandang, String zona, String namaHewan, String spesies, int umur,
            String statusKesehatan) {
        public static Response from(Hewan h) {
            return new Response(h.getId(), h.getKandang().getId(), h.getKandang().getZona(), h.getNamaHewan(),
                    h.getSpesies(), h.getUmur(), h.getStatusKesehatan());
        }
    }
}
