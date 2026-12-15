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
@RequestMapping("/api/penugasan-area")
public class PenugasanController {

    private final PenugasanService service;

    public PenugasanController(PenugasanService service) {
        this.service = service;
    }

    @GetMapping
    @RequiresRole({KOORDINATOR_ZOOKEEPER, ADMIN})
    public List<MasterDto.PenugasanRes> daftar() {
        return service.daftar().stream().map(MasterDto.PenugasanRes::from).toList();
    }

    @GetMapping("/saya")
    @RequiresRole({ZOOKEEPER})
    public List<MasterDto.PenugasanRes> saya(@RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        return service.milik(me.idStaff()).stream().map(MasterDto.PenugasanRes::from).toList();
    }

    @PostMapping
    @RequiresRole({KOORDINATOR_ZOOKEEPER})
    @ResponseStatus(HttpStatus.CREATED)
    public MasterDto.PenugasanRes buat(@Valid @RequestBody MasterDto.PenugasanReq r, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me)
            throws ZooException {
        return MasterDto.PenugasanRes.from(service.buat(r.idStaff(), r.idSpesies(), r.idKandang(), me.idStaff()));
    }

    @DeleteMapping("/{id}")
    @RequiresRole({KOORDINATOR_ZOOKEEPER})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void hapus(@PathVariable Long id, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        service.hapus(id, me.idStaff());
    }
}
