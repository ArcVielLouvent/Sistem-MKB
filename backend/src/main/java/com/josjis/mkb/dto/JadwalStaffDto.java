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

public final class JadwalStaffDto {

    private JadwalStaffDto() {
    }

    public record Request(@NotNull Long idStaff, @NotNull Long idKandang, @NotNull LocalDate tanggal,
            @NotNull Shift shift) {
    }

    public record Response(Long id, Long idStaff, String namaStaff, Long idKandang, String zona,
            LocalDate tanggal, Shift shift) {
        public static Response from(JadwalStaff j) {
            return new Response(j.getId(), j.getStaff().getId(), j.getStaff().getNama(), j.getKandang().getId(),
                    j.getKandang().getZona(), j.getTanggal(), j.getShift());
        }
    }
}
