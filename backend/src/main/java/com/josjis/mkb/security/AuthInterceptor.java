package com.josjis.mkb.security;

import com.josjis.mkb.exception.ForbiddenException;
import com.josjis.mkb.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Arrays;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/** Memeriksa token Bearer dan peran (@RequiresRole) sebelum controller dijalankan. */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String ATTR_PRINCIPAL = "principal";

    private final TokenService tokenService;

    public AuthInterceptor(TokenService tokenService) {
        this.tokenService = tokenService;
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

        RequiresRole syarat = method.getMethodAnnotation(RequiresRole.class);
        if (syarat == null) {
            syarat = AnnotatedElementUtils.findMergedAnnotation(method.getBeanType(), RequiresRole.class);
        }
        if (syarat != null && !Arrays.asList(syarat.value()).contains(principal.role())) {
            throw new ForbiddenException("Peran " + principal.role() + " tidak boleh mengakses endpoint ini");
        }
        request.setAttribute(ATTR_PRINCIPAL, principal);
        return true;
    }
}
