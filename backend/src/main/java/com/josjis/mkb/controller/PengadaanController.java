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
@RequestMapping("/api")
public class PengadaanController {

    private final PengadaanService service;

    public PengadaanController(PengadaanService service) {
        this.service = service;
    }

    @GetMapping("/pengadaan")
    @RequiresRole({STAF_GUDANG, ADMIN})
    public List<GudangDto.PengadaanRes> daftar() {
        return service.daftar().stream().map(GudangDto.PengadaanRes::from).toList();
    }

    @PostMapping("/pengadaan")
    @RequiresRole({STAF_GUDANG})
    @ResponseStatus(HttpStatus.CREATED)
    public GudangDto.PengadaanRes ajukan(@Valid @RequestBody GudangDto.PengadaanReq r,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) throws ZooException {
        return GudangDto.PengadaanRes.from(service.ajukan(
                r.items().stream().map(b -> new PengadaanService.BarisAdaan(b.idItem(), b.jumlah())).toList(), me.idStaff()));
    }

    @PutMapping("/pengadaan/{id}/setuju")
    @RequiresRole({KEPALA_GUDANG})
    public GudangDto.PengadaanRes setuju(@PathVariable Long id, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me)
            throws ZooException {
        return GudangDto.PengadaanRes.from(service.putuskan(id, true, me.idStaff()));
    }

    @PutMapping("/pengadaan/{id}/tolak")
    @RequiresRole({KEPALA_GUDANG})
    public GudangDto.PengadaanRes tolak(@PathVariable Long id, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me)
            throws ZooException {
        return GudangDto.PengadaanRes.from(service.putuskan(id, false, me.idStaff()));
    }

    @PostMapping("/pengadaan/{id}/terima")
    @RequiresRole({STAF_GUDANG})
    public GudangDto.PengadaanRes terima(@PathVariable Long id, @RequestBody(required = false) GudangDto.TerimaAdaanReq r,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) throws ZooException {
        return GudangDto.PengadaanRes.from(service.terima(id, r == null ? null : r.diterima(), me.idStaff()));
    }

    @GetMapping("/stok-opname")
    @RequiresRole({STAF_GUDANG, ADMIN})
    public List<GudangDto.OpnameRes> daftarOpname() {
        return service.daftarOpname().stream().map(GudangDto.OpnameRes::from).toList();
    }

    @PostMapping("/stok-opname")
    @RequiresRole({STAF_GUDANG})
    @ResponseStatus(HttpStatus.CREATED)
    public GudangDto.OpnameRes hitung(@Valid @RequestBody GudangDto.OpnameReq r,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) throws ZooException {
        return GudangDto.OpnameRes.from(service.hitung(
                r.hitungan().stream().map(b -> new PengadaanService.BarisAdaan(b.idItem(), b.jumlah())).toList(), me.idStaff()));
    }

    @PostMapping("/stok-opname/{id}/periksa")
    @RequiresRole({KEPALA_GUDANG})
    public GudangDto.OpnameRes periksa(@PathVariable Long id, @RequestBody(required = false) GudangDto.PeriksaOpnameReq r,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) throws ZooException {
        return GudangDto.OpnameRes.from(service.periksa(id, r == null ? null : r.alasan(), me.idStaff()));
    }
}
