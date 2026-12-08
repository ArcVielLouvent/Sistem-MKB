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

public final class KandangDto {

    private KandangDto() {
    }

    public record Request(@NotBlank @Size(max = 50) String zona, @Min(1) int kapasitasMaks,
            @NotBlank @Size(max = 30) String statusKebersihan) {
    }

    public record Kebersihan(@NotBlank @Size(max = 30) String statusKebersihan) {
    }

    public record Response(Long id, String zona, int kapasitasMaks, String statusKebersihan, int jumlahHewan,
            int sisaKapasitas) {
        public static Response from(Kandang k) {
            return new Response(k.getId(), k.getZona(), k.getKapasitasMaks(), k.getStatusKebersihan(),
                    k.getDaftarHewan().size(), k.cekKapasitas());
        }
    }
}
