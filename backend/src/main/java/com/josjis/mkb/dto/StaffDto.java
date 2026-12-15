package com.josjis.mkb.dto;

import com.josjis.mkb.domain.DokterHewan;
import com.josjis.mkb.domain.Spesies;
import com.josjis.mkb.domain.Staff;
import com.josjis.mkb.domain.enums.RoleStaff;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.TreeSet;

public final class StaffDto {

    private StaffDto() {
    }

    public record Login(@NotBlank String username, @NotBlank String password) {
    }

    public record Create(@NotBlank @Size(max = 100) String nama, @NotBlank @Size(max = 50) String username,
            @NotBlank @Size(min = 8, max = 100) String password, @NotNull RoleStaff role) {
    }

    /** password dan role opsional: bila kosong tidak diubah. */
    public record Update(@NotBlank @Size(max = 100) String nama, String password, RoleStaff role) {
    }

    public record Aktif(boolean aktif) {
    }

    public record Spesialisasi(@NotNull List<Long> idSpesies) {
    }

    public record Response(Long id, String nama, String username, RoleStaff role, boolean aktif, List<String> hakAkses,
            List<Long> spesialisasi) {
        public static Response from(Staff s) {
            List<Long> spes = s instanceof DokterHewan d
                    ? d.getSpesialisasi().stream().map(Spesies::getId).sorted().toList() : List.of();
            return new Response(s.getId(), s.getNama(), s.getUsername(), s.getRole(), s.isAktif(),
                    List.copyOf(new TreeSet<>(s.getHakAkses())), spes);
        }
    }

    public record TokenResponse(String token, Response user) {
    }
}
