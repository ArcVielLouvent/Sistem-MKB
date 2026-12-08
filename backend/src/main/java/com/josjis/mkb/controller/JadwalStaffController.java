package com.josjis.mkb.controller;

import static com.josjis.mkb.domain.enums.RoleStaff.*;

import com.josjis.mkb.domain.*;
import com.josjis.mkb.domain.enums.*;
import com.josjis.mkb.dto.*;
import com.josjis.mkb.exception.*;
import com.josjis.mkb.security.AuthInterceptor;
import com.josjis.mkb.security.AuthPrincipal;
import com.josjis.mkb.security.RequiresRole;
import com.josjis.mkb.security.TokenService;
import com.josjis.mkb.service.*;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jadwal-staff")
public class JadwalStaffController {

    private final JadwalStaffService service;

    public JadwalStaffController(JadwalStaffService service) {
        this.service = service;
    }

    @PostMapping
    @RequiresRole({ADMIN})
    @ResponseStatus(HttpStatus.CREATED)
    public JadwalStaffDto.Response buat(@Valid @RequestBody JadwalStaffDto.Request req)
            throws InvalidStaffRoleException, InvalidStateException {
        return JadwalStaffDto.Response.from(service.buat(req));
    }

    @GetMapping
    @RequiresRole({ADMIN, ZOOKEEPER})
    public List<JadwalStaffDto.Response> daftar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tanggal,
            @RequestParam(required = false) Long idStaff) {
        return service.daftar(tanggal, idStaff).stream().map(JadwalStaffDto.Response::from).toList();
    }

    @PutMapping("/{id}")
    @RequiresRole({ADMIN})
    public JadwalStaffDto.Response ubah(@PathVariable Long id, @Valid @RequestBody JadwalStaffDto.Request req)
            throws InvalidStateException {
        return JadwalStaffDto.Response.from(service.ubah(id, req));
    }

    @DeleteMapping("/{id}")
    @RequiresRole({ADMIN})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void hapus(@PathVariable Long id) {
        service.hapus(id);
    }
}
