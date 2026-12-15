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
@RequestMapping("/api/spesies")
public class SpesiesController {

    private final SpesiesService service;

    public SpesiesController(SpesiesService service) {
        this.service = service;
    }

    @GetMapping
    public List<MasterDto.SpesiesRes> daftar() {
        return service.daftar().stream().map(MasterDto.SpesiesRes::from).toList();
    }

    @PostMapping
    @RequiresRole({ADMIN})
    @ResponseStatus(HttpStatus.CREATED)
    public MasterDto.SpesiesRes buat(@Valid @RequestBody MasterDto.SpesiesReq r, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me)
            throws ZooException {
        return MasterDto.SpesiesRes.from(service.buat(r.namaSpesies(), r.kategori(), r.jenisPakan(), me.idStaff()));
    }

    @PutMapping("/{id}")
    @RequiresRole({ADMIN})
    public MasterDto.SpesiesRes ubah(@PathVariable Long id, @Valid @RequestBody MasterDto.SpesiesReq r,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        return MasterDto.SpesiesRes.from(service.ubah(id, r.namaSpesies(), r.kategori(), r.jenisPakan(), me.idStaff()));
    }

    @DeleteMapping("/{id}")
    @RequiresRole({ADMIN})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void hapus(@PathVariable Long id, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        service.hapus(id, me.idStaff());
    }
}
