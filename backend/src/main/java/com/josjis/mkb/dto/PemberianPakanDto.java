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

public final class PemberianPakanDto {

    private PemberianPakanDto() {
    }

    /** idStaff harus staff berperan ZOOKEEPER yang bertugas memberi pakan. */
    public record Request(@NotNull Long idHewan, @NotNull Long idItem, @NotNull Long idStaff,
            @NotNull LocalDateTime waktuPakan, @Min(1) int jumlahPakan) {
    }

    public record Response(Long id, Long idHewan, String namaHewan, Long idItem, String namaItem, Long idStaff,
            String namaStaff, LocalDateTime waktuPakan, int jumlahPakan, StatusPakan status) {
        public static Response from(PemberianPakan p) {
            return new Response(p.getId(), p.getHewan().getId(), p.getHewan().getNamaHewan(), p.getItem().getId(),
                    p.getItem().getNamaItem(), p.getStaff().getId(), p.getStaff().getNama(), p.getWaktuPakan(),
                    p.getJumlahPakan(), p.getStatus());
        }
    }
}
