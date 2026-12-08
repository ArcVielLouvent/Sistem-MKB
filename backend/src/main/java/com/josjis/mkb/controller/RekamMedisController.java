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
@RequestMapping("/api/rekam-medis")
public class RekamMedisController {

    private final RekamMedisService service;

    public RekamMedisController(RekamMedisService service) {
        this.service = service;
    }

    /** Dokter mencatat pemeriksaan; obat yang dipakai memotong stok gudang (relasi extend). */
    @PostMapping
    @RequiresRole({DOKTER_HEWAN})
    @ResponseStatus(HttpStatus.CREATED)
    public RekamMedisDto.Response catat(@Valid @RequestBody RekamMedisDto.Request req, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me)
            throws InvalidStaffRoleException, InvalidItemTypeException, InsufficientStockException {
        return RekamMedisDto.Response.from(service.catat(req, me.idStaff()));
    }

    @GetMapping
    @RequiresRole({ADMIN, ZOOKEEPER, DOKTER_HEWAN})
    public List<RekamMedisDto.Response> daftar(@RequestParam(required = false) Long idHewan) {
        return service.daftar(idHewan).stream().map(RekamMedisDto.Response::from).toList();
    }

    @GetMapping("/{id}")
    @RequiresRole({ADMIN, ZOOKEEPER, DOKTER_HEWAN})
    public RekamMedisDto.Response ambil(@PathVariable Long id) {
        return RekamMedisDto.Response.from(service.ambil(id));
    }
}
