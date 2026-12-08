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
@RequestMapping("/api/hewan")
public class HewanController {

    private final HewanService service;

    public HewanController(HewanService service) {
        this.service = service;
    }

    @PostMapping
    @RequiresRole({ADMIN, ZOOKEEPER})
    @ResponseStatus(HttpStatus.CREATED)
    public HewanDto.Response buat(@Valid @RequestBody HewanDto.Request req) throws EnclosureFullException {
        return HewanDto.Response.from(service.buat(req));
    }

    @GetMapping
    @RequiresRole({ADMIN, ZOOKEEPER, DOKTER_HEWAN})
    public List<HewanDto.Response> daftar(@RequestParam(required = false) Long idKandang) {
        return service.daftar(idKandang).stream().map(HewanDto.Response::from).toList();
    }

    @GetMapping("/{id}")
    @RequiresRole({ADMIN, ZOOKEEPER, DOKTER_HEWAN})
    public HewanDto.Response ambil(@PathVariable Long id) {
        return HewanDto.Response.from(service.ambil(id));
    }

    @PutMapping("/{id}")
    @RequiresRole({ADMIN, ZOOKEEPER})
    public HewanDto.Response ubah(@PathVariable Long id, @Valid @RequestBody HewanDto.Update req) {
        return HewanDto.Response.from(service.ubah(id, req));
    }

    /** updateStatus(): dokter hewan memperbarui kondisi kesehatan. */
    @PutMapping("/{id}/status")
    @RequiresRole({ADMIN, ZOOKEEPER, DOKTER_HEWAN})
    public HewanDto.Response status(@PathVariable Long id, @Valid @RequestBody HewanDto.Status req) {
        return HewanDto.Response.from(service.updateStatus(id, req.statusKesehatan()));
    }

    @PutMapping("/{id}/kandang")
    @RequiresRole({ADMIN, ZOOKEEPER})
    public HewanDto.Response pindah(@PathVariable Long id, @Valid @RequestBody HewanDto.Pindah req)
            throws EnclosureFullException {
        return HewanDto.Response.from(service.pindahKandang(id, req.idKandang()));
    }

    @DeleteMapping("/{id}")
    @RequiresRole({ADMIN, ZOOKEEPER})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void hapus(@PathVariable Long id) {
        service.hapus(id);
    }
}
