package com.josjis.mkb.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.josjis.mkb.domain.enums.RoleStaff;
import com.josjis.mkb.exception.UnauthorizedException;
import org.junit.jupiter.api.Test;

class TokenServiceTest {

    private final TokenService service = new TokenService("rahasia-tes-1234567890", 1);

    @Test
    void tokenBolakBalik() {
        AuthPrincipal p = service.verifikasi(service.buat(42L, RoleStaff.DOKTER_HEWAN));
        assertEquals(42L, p.idStaff());
        assertEquals(RoleStaff.DOKTER_HEWAN, p.role());
    }

    @Test
    void tokenDiubahDitolak() {
        String token = service.buat(1L, RoleStaff.ZOOKEEPER);
        String[] bagian = token.split("\\.");
        String palsu = new TokenService("rahasia-tes-1234567890", 1).buat(1L, RoleStaff.ADMIN).split("\\.")[0]
                + "." + bagian[1];
        assertThrows(UnauthorizedException.class, () -> service.verifikasi(palsu));
        assertThrows(UnauthorizedException.class, () -> service.verifikasi("sampah"));
        assertThrows(UnauthorizedException.class, () -> service.verifikasi(null));
    }

    @Test
    void tokenKedaluwarsaDitolak() {
        TokenService cepat = new TokenService("rahasia-tes-1234567890", -1);
        assertThrows(UnauthorizedException.class, () -> cepat.verifikasi(cepat.buat(1L, RoleStaff.ADMIN)));
    }

    @Test
    void secretPendekDitolak() {
        assertThrows(IllegalStateException.class, () -> new TokenService("pendek", 1));
    }

    @Test
    void secretKosongMembuatKunciAcakPerProses() {
        TokenService a = new TokenService("", 1);
        TokenService b = new TokenService("", 1);
        String token = a.buat(7L, RoleStaff.KEPALA_GUDANG);
        assertEquals(RoleStaff.KEPALA_GUDANG, a.verifikasi(token).role());
        assertThrows(UnauthorizedException.class, () -> b.verifikasi(token));
    }
}
