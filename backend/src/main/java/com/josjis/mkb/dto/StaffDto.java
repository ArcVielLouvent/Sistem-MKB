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

public final class StaffDto {

    private StaffDto() {
    }

    public record Create(@NotBlank @Size(max = 100) String nama,
            @NotBlank @Size(min = 3, max = 50) String username,
            @NotBlank @Size(min = 6, max = 72) String password,
            @NotNull RoleStaff role) {
    }

    public record Update(@Size(max = 100) String nama, @Size(min = 6, max = 72) String password) {
    }

    public record Login(@NotBlank String username, @NotBlank String password) {
    }

    public record TokenResponse(String token, Response staff) {
    }

    public record Response(Long id, String nama, String username, RoleStaff role, Set<String> hakAkses) {
        public static Response from(Staff s) {
            return new Response(s.getId(), s.getNama(), s.getUsername(), s.getRole(), s.getHakAkses());
        }
    }
}
