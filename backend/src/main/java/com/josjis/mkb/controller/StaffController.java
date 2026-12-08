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
@RequestMapping("/api/staff")
@RequiresRole({ADMIN})
public class StaffController {

    private final StaffService service;

    public StaffController(StaffService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StaffDto.Response buat(@Valid @RequestBody StaffDto.Create req) throws InvalidStateException {
        return StaffDto.Response.from(service.buat(req.role(), req.nama(), req.username(), req.password()));
    }

    @GetMapping
    public List<StaffDto.Response> daftar() {
        return service.daftar().stream().map(StaffDto.Response::from).toList();
    }

    @GetMapping("/{id}")
    public StaffDto.Response ambil(@PathVariable Long id) {
        return StaffDto.Response.from(service.ambil(id));
    }

    @PutMapping("/{id}")
    public StaffDto.Response ubah(@PathVariable Long id, @Valid @RequestBody StaffDto.Update req) {
        return StaffDto.Response.from(service.ubah(id, req.nama(), req.password()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void hapus(@PathVariable Long id) {
        service.hapus(id);
    }
}
