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
@RequestMapping("/api/item-gudang")
public class ItemGudangController {

    private final ItemGudangService service;

    public ItemGudangController(ItemGudangService service) {
        this.service = service;
    }

    @PostMapping
    @RequiresRole({STAFF_GUDANG})
    @ResponseStatus(HttpStatus.CREATED)
    public ItemGudangDto.Response buat(@Valid @RequestBody ItemGudangDto.Request req, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        return ItemGudangDto.Response.from(service.buat(req, me.idStaff()));
    }

    @GetMapping
    @RequiresRole({ADMIN, ZOOKEEPER, DOKTER_HEWAN, STAFF_GUDANG})
    public List<ItemGudangDto.Response> daftar(@RequestParam(required = false) JenisItem jenis) {
        return service.daftar(jenis).stream().map(ItemGudangDto.Response::from).toList();
    }

    @GetMapping("/{id}")
    @RequiresRole({ADMIN, ZOOKEEPER, DOKTER_HEWAN, STAFF_GUDANG})
    public ItemGudangDto.Response ambil(@PathVariable Long id) {
        return ItemGudangDto.Response.from(service.ambil(id));
    }

    @PutMapping("/{id}")
    @RequiresRole({STAFF_GUDANG})
    public ItemGudangDto.Response ubah(@PathVariable Long id, @Valid @RequestBody ItemGudangDto.Update req) {
        return ItemGudangDto.Response.from(service.ubah(id, req));
    }

    /** tambahStok(): pengadaan / stok masuk. */
    @PostMapping("/{id}/stok-masuk")
    @RequiresRole({STAFF_GUDANG})
    public ItemGudangDto.Response stokMasuk(@PathVariable Long id, @Valid @RequestBody ItemGudangDto.Mutasi req,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        return ItemGudangDto.Response.from(service.stokMasuk(id, req.jumlah(), me.idStaff()));
    }

    /** kurangiStok(): stok keluar manual (rusak, kedaluwarsa, dll). */
    @PostMapping("/{id}/stok-keluar")
    @RequiresRole({STAFF_GUDANG})
    public ItemGudangDto.Response stokKeluar(@PathVariable Long id, @Valid @RequestBody ItemGudangDto.Mutasi req,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) throws InsufficientStockException {
        return ItemGudangDto.Response.from(service.stokKeluar(id, req.jumlah(), me.idStaff()));
    }

    @GetMapping("/{id}/log")
    @RequiresRole({ADMIN, STAFF_GUDANG})
    public List<ItemGudangDto.LogResponse> log(@PathVariable Long id) {
        return service.log(id).stream().map(ItemGudangDto.LogResponse::from).toList();
    }

    @DeleteMapping("/{id}")
    @RequiresRole({STAFF_GUDANG})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void hapus(@PathVariable Long id) {
        service.hapus(id);
    }
}
