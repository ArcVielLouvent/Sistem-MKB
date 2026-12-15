package com.josjis.mkb.dto;

import com.josjis.mkb.domain.DetailOpname;
import com.josjis.mkb.domain.ItemGudang;
import com.josjis.mkb.domain.ItemPengadaan;
import com.josjis.mkb.domain.ItemPermintaan;
import com.josjis.mkb.domain.LogStok;
import com.josjis.mkb.domain.Pengadaan;
import com.josjis.mkb.domain.Permintaan;
import com.josjis.mkb.domain.StokOpname;
import com.josjis.mkb.domain.enums.JenisItem;
import com.josjis.mkb.domain.enums.StatusOpname;
import com.josjis.mkb.domain.enums.StatusPengadaan;
import com.josjis.mkb.domain.enums.StatusPermintaan;
import com.josjis.mkb.domain.enums.SumberMutasi;
import com.josjis.mkb.domain.enums.TipeMutasi;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** DTO kelompok Gudang & Stok. */
public final class GudangDto {

    private GudangDto() {
    }

    public record ItemReq(@NotNull JenisItem jenis, @NotBlank @Size(max = 100) String namaItem, @NotBlank @Size(max = 20) String satuan,
            @NotNull @DecimalMin("0") BigDecimal stokAwal, @NotNull @DecimalMin("0") BigDecimal ambangMinimum, LocalDate kadaluarsa) {
    }

    public record ItemUpdate(@NotBlank @Size(max = 100) String namaItem, @NotBlank @Size(max = 20) String satuan,
            @NotNull @DecimalMin("0") BigDecimal ambangMinimum, LocalDate kadaluarsa) {
    }

    public record ItemRes(Long id, String namaItem, JenisItem jenis, String satuan, BigDecimal jumlahStok,
            BigDecimal ambangMinimum, boolean menipis, LocalDate kadaluarsa) {
        public static ItemRes from(ItemGudang i) {
            return new ItemRes(i.getId(), i.getNamaItem(), i.getJenis(), i.getSatuan(), i.getJumlahStok(),
                    i.getAmbangMinimum(), i.stokMenipis(), i.getKadaluarsa());
        }
    }

    public record LogRes(Long id, Long idItem, String namaItem, String pencatat, String pengambil, Long idPermintaan,
            TipeMutasi tipe, SumberMutasi sumber, BigDecimal jumlah, Instant waktu) {
        public static LogRes from(LogStok l) {
            return new LogRes(l.getId(), l.getItem().getId(), l.getItem().getNamaItem(), l.getPencatat().getNama(),
                    l.getPengambil() == null ? null : l.getPengambil().getNama(),
                    l.getPermintaan() == null ? null : l.getPermintaan().getId(), l.getTipe(), l.getSumber(), l.getJumlah(), l.getWaktu());
        }
    }

    public record Baris(@NotNull Long idItem, @NotNull @DecimalMin("0.01") BigDecimal jumlah) {
    }

    /** Hitungan opname boleh 0, jadi batas minimumnya berbeda dari Baris. */
    public record BarisHitung(@NotNull Long idItem, @NotNull @DecimalMin("0") BigDecimal jumlah) {
    }

    public record PermintaanReq(@NotEmpty @Valid List<Baris> items) {
    }

    public record TolakReq(@NotBlank String alasan) {
    }

    /** key = id barang, value = jumlah sisa yang dikembalikan. */
    public record KembalikanReq(@NotEmpty Map<Long, @DecimalMin("0.01") BigDecimal> sisa) {
    }

    public record ItemMintaRes(Long idItem, String namaItem, BigDecimal diminta, BigDecimal diserahkan, BigDecimal dikembalikan) {
        public static ItemMintaRes from(ItemPermintaan i) {
            return new ItemMintaRes(i.getItem().getId(), i.getItem().getNamaItem(), i.getJumlahDiminta(), i.getJumlahDiserahkan(),
                    i.getJumlahDikembalikan());
        }
    }

    public record PermintaanRes(Long id, JenisItem jenis, StatusPermintaan status, Long idPemohon, String namaPemohon,
            String namaPenyetuju, String namaPenyerah, Instant waktuAjuan, List<ItemMintaRes> items) {
        public static PermintaanRes from(Permintaan p) {
            return new PermintaanRes(p.getId(), p.jenisBarang(), p.getStatus(), p.getPemohon().getId(), p.getPemohon().getNama(),
                    p.getPenyetuju() == null ? null : p.getPenyetuju().getNama(),
                    p.getPenyerah() == null ? null : p.getPenyerah().getNama(), p.getWaktuAjuan(),
                    p.getItems().stream().map(ItemMintaRes::from).toList());
        }
    }

    public record PengadaanReq(@NotEmpty @Valid List<Baris> items) {
    }

    /** Opsional: key = id barang, value = jumlah diterima. Kosong berarti diterima sesuai ajuan. */
    public record TerimaAdaanReq(Map<Long, BigDecimal> diterima) {
    }

    public record ItemAdaanRes(Long idItem, String namaItem, BigDecimal diajukan, BigDecimal diterima) {
        public static ItemAdaanRes from(ItemPengadaan i) {
            return new ItemAdaanRes(i.getItem().getId(), i.getItem().getNamaItem(), i.getJumlahDiajukan(), i.getJumlahDiterima());
        }
    }

    public record PengadaanRes(Long id, StatusPengadaan status, String namaPengaju, String namaPenyetuju, String namaPenerima,
            LocalDate tanggal, List<ItemAdaanRes> items) {
        public static PengadaanRes from(Pengadaan p) {
            return new PengadaanRes(p.getId(), p.getStatus(), p.getPengaju().getNama(),
                    p.getPenyetuju() == null ? null : p.getPenyetuju().getNama(),
                    p.getPenerima() == null ? null : p.getPenerima().getNama(), p.getTanggal(),
                    p.getItems().stream().map(ItemAdaanRes::from).toList());
        }
    }

    public record OpnameReq(@NotEmpty @Valid List<BarisHitung> hitungan) {
    }

    /** key = id barang, value = alasan koreksi (wajib untuk barang yang selisih). */
    public record PeriksaOpnameReq(Map<Long, String> alasan) {
    }

    public record DetailOpnameRes(Long idItem, String namaItem, BigDecimal stokSistem, BigDecimal stokFisik, BigDecimal selisih,
            String alasanKoreksi) {
        public static DetailOpnameRes from(DetailOpname d) {
            return new DetailOpnameRes(d.getItem().getId(), d.getItem().getNamaItem(), d.getStokSistem(), d.getStokFisik(),
                    d.selisih(), d.getAlasanKoreksi());
        }
    }

    public record OpnameRes(Long id, StatusOpname status, String namaPelaksana, String namaPemeriksa, LocalDate tanggal,
            List<DetailOpnameRes> detail) {
        public static OpnameRes from(StokOpname o) {
            return new OpnameRes(o.getId(), o.getStatus(), o.getPelaksana().getNama(),
                    o.getPemeriksa() == null ? null : o.getPemeriksa().getNama(), o.getTanggal(),
                    o.getDetail().stream().map(DetailOpnameRes::from).toList());
        }
    }
}
