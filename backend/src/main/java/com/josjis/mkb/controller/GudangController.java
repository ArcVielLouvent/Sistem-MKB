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
public class GudangController {

    private final GudangService service;

    public GudangController(GudangService service) {
        this.service = service;
    }

    /** Semua staf yang login boleh melihat stok. */
    @GetMapping("/item-gudang")
    public List<GudangDto.ItemRes> daftar(@RequestParam(required = false) JenisItem jenis) {
        return service.daftar(jenis).stream().map(GudangDto.ItemRes::from).toList();
    }

    @GetMapping("/item-gudang/menipis")
    public List<GudangDto.ItemRes> menipis() {
        return service.menipis().stream().map(GudangDto.ItemRes::from).toList();
    }

    @GetMapping("/item-gudang/{id}")
    public GudangDto.ItemRes ambil(@PathVariable Long id) {
        return GudangDto.ItemRes.from(service.ambil(id));
    }

    @PostMapping("/item-gudang")
    @RequiresRole({STAF_GUDANG})
    @ResponseStatus(HttpStatus.CREATED)
    public GudangDto.ItemRes buat(@Valid @RequestBody GudangDto.ItemReq r, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        return GudangDto.ItemRes.from(service.buat(r.jenis(), r.namaItem(), r.satuan(), r.stokAwal(), r.ambangMinimum(), r.kadaluarsa(), me.idStaff()));
    }

    @PutMapping("/item-gudang/{id}")
    @RequiresRole({STAF_GUDANG})
    public GudangDto.ItemRes ubah(@PathVariable Long id, @Valid @RequestBody GudangDto.ItemUpdate r,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        return GudangDto.ItemRes.from(service.ubah(id, r.namaItem(), r.satuan(), r.ambangMinimum(), r.kadaluarsa(), me.idStaff()));
    }

    @DeleteMapping("/item-gudang/{id}")
    @RequiresRole({STAF_GUDANG})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void hapus(@PathVariable Long id, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        service.hapus(id, me.idStaff());
    }

    @GetMapping("/log-stok")
    @RequiresRole({KEPALA_GUDANG, ADMIN})
    public List<GudangDto.LogRes> log(@RequestParam(required = false) Long idItem) {
        return service.log(idItem).stream().map(GudangDto.LogRes::from).toList();
    }
}
