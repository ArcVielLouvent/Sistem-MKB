package com.josjis.mkb.security;

import com.josjis.mkb.domain.Staff;
import com.josjis.mkb.exception.ForbiddenException;
import com.josjis.mkb.exception.UnauthorizedException;
import com.josjis.mkb.repository.StaffRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Arrays;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Alur setiap request (system flow): token valid? -> akun masih aktif? -> peran boleh mengakses endpoint?
 * Peran mewarisi: Koordinator Zookeeper lolos syarat ZOOKEEPER, Kepala Gudang lolos syarat STAF_GUDANG.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String ATTR_PRINCIPAL = "principal";

    private final TokenService tokenService;
    private final StaffRepository staffRepository;

    public AuthInterceptor(TokenService tokenService, StaffRepository staffRepository) {
        this.tokenService = tokenService;
        this.staffRepository = staffRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod()) || !(handler instanceof HandlerMethod method)) {
            return true;
        }
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new UnauthorizedException("Wajib login: header Authorization Bearer tidak ada");
        }
        AuthPrincipal principal = tokenService.verifikasi(header.substring(7).trim());
        boolean aktif = staffRepository.findById(principal.idStaff()).map(Staff::isAktif).orElse(false);
        if (!aktif) {
            throw new UnauthorizedException("Akun tidak ditemukan atau sudah dinonaktifkan");
        }

        RequiresRole syarat = method.getMethodAnnotation(RequiresRole.class);
        if (syarat == null) {
            syarat = AnnotatedElementUtils.findMergedAnnotation(method.getBeanType(), RequiresRole.class);
        }
        if (syarat != null && Arrays.stream(syarat.value()).noneMatch(r -> principal.role().bisaSebagai(r))) {
            throw new ForbiddenException("Peran " + principal.role() + " tidak boleh mengakses endpoint ini");
        }
        request.setAttribute(ATTR_PRINCIPAL, principal);
        return true;
    }
}
