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

public final class ItemGudangDto {

    private ItemGudangDto() {
    }

    public record Request(@NotBlank @Size(max = 100) String namaItem, @NotNull JenisItem jenisItem,
            @Min(0) int jumlahStok, @NotBlank @Size(max = 20) String satuan) {
    }

    public record Update(@NotBlank @Size(max = 100) String namaItem, @NotBlank @Size(max = 20) String satuan) {
    }

    public record Mutasi(@Min(1) int jumlah) {
    }

    public record Response(Long id, String namaItem, JenisItem jenisItem, int jumlahStok, String satuan) {
        public static Response from(ItemGudang i) {
            return new Response(i.getId(), i.getNamaItem(), i.getJenisItem(), i.getJumlahStok(), i.getSatuan());
        }
    }

    public record LogResponse(Long id, Long idItem, Long idStaff, String namaStaff, TipeMutasi tipeMutasi,
            int jumlah, LocalDate tanggal) {
        public static LogResponse from(LogStokGudang l) {
            return new LogResponse(l.getId(), l.getItem().getId(), l.getStaff().getId(), l.getStaff().getNama(),
                    l.getTipeMutasi(), l.getJumlah(), l.getTanggal());
        }
    }
}
