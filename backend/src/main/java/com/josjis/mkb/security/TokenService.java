package com.josjis.mkb.security;

import com.josjis.mkb.domain.enums.RoleStaff;
import com.josjis.mkb.exception.UnauthorizedException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Token stateless bertanda tangan HMAC-SHA256: base64url("id:ROLE:expiredEpochDetik") + "." + base64url(tandatangan).
 * Cukup untuk skala tugas besar; untuk produksi sungguhan pakai JWT/OAuth.
 */
@Component
public class TokenService {

    private static final String ALGO = "HmacSHA256";

    private final byte[] secret;
    private final long ttlSeconds;

    public TokenService(@Value("${app.auth.secret}") String secret,
            @Value("${app.auth.ttl-hours:12}") long ttlHours) {
        if (secret == null || secret.isBlank()) {
            // Tanpa AUTH_SECRET: kunci acak per proses (tidak ada rahasia yang perlu dibagikan antar laptop).
            // Konsekuensi: semua token tidak berlaku setelah aplikasi restart. Untuk staging/produksi isi AUTH_SECRET.
            byte[] acak = new byte[32];
            new java.security.SecureRandom().nextBytes(acak);
            this.secret = acak;
        } else if (secret.length() < 16) {
            throw new IllegalStateException("app.auth.secret minimal 16 karakter");
        } else {
            this.secret = secret.getBytes(StandardCharsets.UTF_8);
        }
        this.ttlSeconds = ttlHours * 3600;
    }

    public String buat(Long idStaff, RoleStaff role) {
        long exp = Instant.now().getEpochSecond() + ttlSeconds;
        String payload = idStaff + ":" + role.name() + ":" + exp;
        String body = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        return body + "." + tandatangani(body);
    }

    public AuthPrincipal verifikasi(String token) {
        if (token == null || token.isBlank()) {
            throw new UnauthorizedException("Token tidak ada");
        }
        int titik = token.indexOf('.');
        if (titik <= 0) {
            throw new UnauthorizedException("Token tidak valid");
        }
        String body = token.substring(0, titik);
        String sig = token.substring(titik + 1);
        byte[] harapan = tandatangani(body).getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(harapan, sig.getBytes(StandardCharsets.UTF_8))) {
            throw new UnauthorizedException("Tanda tangan token tidak valid");
        }
        try {
            String payload = new String(Base64.getUrlDecoder().decode(body), StandardCharsets.UTF_8);
            String[] bagian = payload.split(":");
            if (bagian.length != 3) {
                throw new UnauthorizedException("Token tidak valid");
            }
            if (Long.parseLong(bagian[2]) < Instant.now().getEpochSecond()) {
                throw new UnauthorizedException("Token sudah kedaluwarsa");
            }
            return new AuthPrincipal(Long.valueOf(bagian[0]), RoleStaff.valueOf(bagian[1]));
        } catch (IllegalArgumentException e) {
            throw new UnauthorizedException("Token tidak valid");
        }
    }

    private String tandatangani(String body) {
        try {
            Mac mac = Mac.getInstance(ALGO);
            mac.init(new SecretKeySpec(secret, ALGO));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(body.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HMAC tidak tersedia", e);
        }
    }
}
