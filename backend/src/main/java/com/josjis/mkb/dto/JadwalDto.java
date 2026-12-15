package com.josjis.mkb.dto;

import com.josjis.mkb.domain.JadwalJaga;
import com.josjis.mkb.domain.TukarShift;
import com.josjis.mkb.domain.enums.Shift;
import com.josjis.mkb.domain.enums.StatusTukarShift;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public final class JadwalDto {

    private JadwalDto() {
    }

    public record Req(@NotNull Long idStaff, @NotNull LocalDate tanggal, @NotNull Shift shift) {
    }

    public record Res(Long id, Long idStaff, String namaStaff, Long idPenyusun, LocalDate tanggal, Shift shift, boolean dibebaskan) {
        public static Res from(JadwalJaga j) {
            return new Res(j.getId(), j.getStaff().getId(), j.getStaff().getNama(), j.getPenyusun().getId(), j.getTanggal(),
                    j.getShift(), j.dibebaskan());
        }
    }

    public record TukarReq(@NotNull Long idJadwal) {
    }

    public record TukarRes(Long id, Long idJadwal, LocalDate tanggal, Shift shift, Long idPengaju, String namaPengaju,
            Long idPenyetuju, StatusTukarShift status) {
        public static TukarRes from(TukarShift t) {
            return new TukarRes(t.getId(), t.getJadwal().getId(), t.getJadwal().getTanggal(), t.getJadwal().getShift(),
                    t.getPengaju().getId(), t.getPengaju().getNama(), t.getPenyetuju() == null ? null : t.getPenyetuju().getId(),
                    t.getStatus());
        }
    }
}
