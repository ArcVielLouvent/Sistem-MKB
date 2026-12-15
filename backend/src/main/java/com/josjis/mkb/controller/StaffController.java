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
@RequestMapping("/api/staff")
public class StaffController {

    private final StaffService service;

    public StaffController(StaffService service) {
        this.service = service;
    }

    /** Admin dan Koordinator (untuk memilih zookeeper saat menyusun jadwal/penugasan). */
    @GetMapping
    @RequiresRole({ADMIN, KOORDINATOR_ZOOKEEPER})
    public List<StaffDto.Response> daftar() {
        return service.daftar().stream().map(StaffDto.Response::from).toList();
    }

    @GetMapping("/{id}")
    @RequiresRole({ADMIN})
    public StaffDto.Response ambil(@PathVariable Long id) {
        return StaffDto.Response.from(service.ambil(id));
    }

    @PostMapping
    @RequiresRole({ADMIN})
    @ResponseStatus(HttpStatus.CREATED)
    public StaffDto.Response buat(@Valid @RequestBody StaffDto.Create req, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me)
            throws ZooException {
        return StaffDto.Response.from(service.buat(req.role(), req.nama(), req.username(), req.password(), me.idStaff()));
    }

    @PutMapping("/{id}")
    @RequiresRole({ADMIN})
    public StaffDto.Response ubah(@PathVariable Long id, @Valid @RequestBody StaffDto.Update req,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        return StaffDto.Response.from(service.ubah(id, req.nama(), req.password(), req.role(), me.idStaff()));
    }

    @PutMapping("/{id}/aktif")
    @RequiresRole({ADMIN})
    public StaffDto.Response aktif(@PathVariable Long id, @RequestBody StaffDto.Aktif req,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) throws ZooException {
        return StaffDto.Response.from(service.aturAktif(id, req.aktif(), me.idStaff()));
    }

    @PutMapping("/{id}/spesialisasi")
    @RequiresRole({ADMIN})
    public StaffDto.Response spesialisasi(@PathVariable Long id, @Valid @RequestBody StaffDto.Spesialisasi req,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) throws ZooException {
        return StaffDto.Response.from(service.aturSpesialisasi(id, req.idSpesies(), me.idStaff()));
    }
}
