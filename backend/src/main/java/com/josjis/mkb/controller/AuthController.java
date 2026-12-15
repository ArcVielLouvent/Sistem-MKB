package com.josjis.mkb.controller;

import static com.josjis.mkb.domain.enums.RoleStaff.*;

import com.josjis.mkb.domain.enums.*;
import com.josjis.mkb.dto.*;
import com.josjis.mkb.exception.*;
import com.josjis.mkb.security.AuthInterceptor;
import com.josjis.mkb.security.AuthPrincipal;
import com.josjis.mkb.security.RequiresRole;
import com.josjis.mkb.service.*;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final StaffService staffService;
    private final com.josjis.mkb.security.TokenService tokenService;

    public AuthController(StaffService staffService, com.josjis.mkb.security.TokenService tokenService) {
        this.staffService = staffService;
        this.tokenService = tokenService;
    }

    /** Akun aktif dan password cocok hash -> token bertanda tangan (id, peran, kedaluwarsa); selain itu 401 generik. */
    @PostMapping("/login")
    public StaffDto.TokenResponse login(@Valid @RequestBody StaffDto.Login req) {
        var s = staffService.login(req.username(), req.password());
        return new StaffDto.TokenResponse(tokenService.buat(s.getId(), s.getRole()), StaffDto.Response.from(s));
    }

    @GetMapping("/me")
    public StaffDto.Response me(@RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        return StaffDto.Response.from(staffService.ambil(me.idStaff()));
    }

    /** Token stateless: klien membuang token. Endpoint ini mengonfirmasi logout(). */
    @PostMapping("/logout")
    public Map<String, Object> logout(@RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        return Map.of("loggedOut", staffService.ambil(me.idStaff()).logout());
    }
}
