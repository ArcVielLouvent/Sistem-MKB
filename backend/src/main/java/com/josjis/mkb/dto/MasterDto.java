package com.josjis.mkb.dto;

import com.josjis.mkb.domain.Hewan;
import com.josjis.mkb.domain.Kandang;
import com.josjis.mkb.domain.KebersihanKandang;
import com.josjis.mkb.domain.KondisiHewan;
import com.josjis.mkb.domain.PenugasanArea;
import com.josjis.mkb.domain.RiwayatPindah;
import com.josjis.mkb.domain.Spesies;
import com.josjis.mkb.domain.enums.KondisiKebersihan;
import com.josjis.mkb.domain.enums.StatusKesehatan;
import com.josjis.mkb.domain.enums.TipeKandang;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;

/** DTO kelompok Kandang & Hewan. */
public final class MasterDto {

    private MasterDto() {
    }

    public record SpesiesReq(@NotBlank @Size(max = 100) String namaSpesies, @NotBlank @Size(max = 50) String kategori,
            @NotBlank @Size(max = 50) String jenisPakan) {
    }

    public record SpesiesRes(Long id, String namaSpesies, String kategori, String jenisPakan) {
        public static SpesiesRes from(Spesies s) {
            return new SpesiesRes(s.getId(), s.getNamaSpesies(), s.getKategori(), s.getJenisPakan());
        }
    }

    public record KandangReq(@NotBlank @Size(max = 30) String kode, @NotBlank @Size(max = 50) String zona,
            @Min(1) int kapasitasMaks, @NotNull TipeKandang tipe, @NotNull Long idSpesies) {
    }

    public record KandangRes(Long id, String kode, String zona, int kapasitasMaks, int sisaKapasitas, TipeKandang tipe,
            KondisiKebersihan statusKebersihan, Long idSpesies, String namaSpesies) {
        public static KandangRes from(Kandang k) {
            return new KandangRes(k.getId(), k.getKode(), k.getZona(), k.getKapasitasMaks(), k.cekKapasitas(), k.getTipe(),
                    k.getStatusKebersihan(), k.getSpesies().getId(), k.getSpesies().getNamaSpesies());
        }
    }

    public record KebersihanReq(@NotNull KondisiKebersihan kondisi) {
    }

    public record KebersihanRes(Long id, Long idKandang, String namaStaff, Instant waktu, KondisiKebersihan kondisi) {
        public static KebersihanRes from(KebersihanKandang k) {
            return new KebersihanRes(k.getId(), k.getKandang().getId(), k.getStaff().getNama(), k.getWaktu(), k.getKondisi());
        }
    }

    public record HewanReq(@NotNull Long idSpesies, @NotNull Long idKandang, @NotBlank @Size(max = 100) String namaHewan,
            @Min(0) int umur) {
    }

    public record HewanUpdate(@NotBlank @Size(max = 100) String namaHewan, @Min(0) int umur) {
    }

    public record HewanRes(Long id, String namaHewan, int umur, StatusKesehatan statusKesehatan, boolean aktif,
            Long idSpesies, String namaSpesies, Long idKandang, String kodeKandang) {
        public static HewanRes from(Hewan h) {
            return new HewanRes(h.getId(), h.getNamaHewan(), h.getUmur(), h.getStatusKesehatan(), h.isAktif(),
                    h.getSpesies().getId(), h.getSpesies().getNamaSpesies(), h.getKandang().getId(), h.getKandang().getKode());
        }
    }

    public record PindahReq(@NotNull Long idKandangTujuan, @Size(max = 255) String alasan) {
    }

    public record PindahRes(Long id, Long idHewan, String kandangAsal, String kandangTujuan, String namaStaff, Instant waktu,
            String alasan) {
        public static PindahRes from(RiwayatPindah r) {
            return new PindahRes(r.getId(), r.getHewan().getId(), r.getKandangAsal().getKode(), r.getKandangTujuan().getKode(),
                    r.getStaff().getNama(), r.getWaktu(), r.getAlasan());
        }
    }

    public record StatusReq(@NotNull StatusKesehatan status) {
    }

    public record KondisiReq(LocalDate tanggal, @NotBlank @Size(max = 50) String nafsuMakan, @NotBlank @Size(max = 255) String perilaku) {
    }

    public record KondisiRes(Long id, Long idHewan, String namaStaff, LocalDate tanggal, String nafsuMakan, String perilaku) {
        public static KondisiRes from(KondisiHewan k) {
            return new KondisiRes(k.getId(), k.getHewan().getId(), k.getStaff().getNama(), k.getTanggal(), k.getNafsuMakan(), k.getPerilaku());
        }
    }

    public record PenugasanReq(@NotNull Long idStaff, Long idSpesies, Long idKandang) {
    }

    public record PenugasanRes(Long id, Long idStaff, String namaStaff, Long idSpesies, String namaSpesies, Long idKandang,
            String kodeKandang) {
        public static PenugasanRes from(PenugasanArea p) {
            return new PenugasanRes(p.getId(), p.getStaff().getId(), p.getStaff().getNama(),
                    p.getSpesies() == null ? null : p.getSpesies().getId(),
                    p.getSpesies() == null ? null : p.getSpesies().getNamaSpesies(),
                    p.getKandang() == null ? null : p.getKandang().getId(),
                    p.getKandang() == null ? null : p.getKandang().getKode());
        }
    }
}
