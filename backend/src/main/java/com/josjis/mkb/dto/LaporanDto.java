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

public final class LaporanDto {

    private LaporanDto() {
    }

    public record PerJenis(String namaKategori, long jumlah, BigDecimal pendapatan) {
    }

    public record StokMenipis(Long idItem, String namaItem, JenisItem jenisItem, int jumlahStok, String satuan) {
    }

    public record Ringkasan(LocalDate dari, LocalDate sampai, BigDecimal totalPendapatan, long jumlahPengunjung,
            List<PerJenis> perJenisTiket, long totalHewan, long hewanTidakSehat, long totalKandang,
            long pemberianPakanSelesai, int batasStokMenipis, List<StokMenipis> stokMenipis) {
    }
}
