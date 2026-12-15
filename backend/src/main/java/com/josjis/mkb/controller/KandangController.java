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
@RequestMapping("/api/kandang")
public class KandangController {

    private final KandangService service;

    public KandangController(KandangService service) {
        this.service = service;
    }

    @GetMapping
    public List<MasterDto.KandangRes> daftar() {
        return service.daftar().stream().map(MasterDto.KandangRes::from).toList();
    }

    @GetMapping("/{id}")
    public MasterDto.KandangRes ambil(@PathVariable Long id) {
        return MasterDto.KandangRes.from(service.ambil(id));
    }

    @PostMapping
    @RequiresRole({KOORDINATOR_ZOOKEEPER})
    @ResponseStatus(HttpStatus.CREATED)
    public MasterDto.KandangRes buat(@Valid @RequestBody MasterDto.KandangReq r, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me)
            throws ZooException {
        return MasterDto.KandangRes.from(service.buat(r.kode(), r.zona(), r.kapasitasMaks(), r.tipe(), r.idSpesies(), me.idStaff()));
    }

    @PutMapping("/{id}")
    @RequiresRole({KOORDINATOR_ZOOKEEPER})
    public MasterDto.KandangRes ubah(@PathVariable Long id, @Valid @RequestBody MasterDto.KandangReq r,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) throws ZooException {
        return MasterDto.KandangRes.from(service.ubah(id, r.zona(), r.kapasitasMaks(), r.tipe(), r.idSpesies(), me.idStaff()));
    }

    @DeleteMapping("/{id}")
    @RequiresRole({KOORDINATOR_ZOOKEEPER})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void hapus(@PathVariable Long id, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) throws ZooException {
        service.hapus(id, me.idStaff());
    }

    @PostMapping("/{id}/kebersihan")
    @RequiresRole({ZOOKEEPER})
    @ResponseStatus(HttpStatus.CREATED)
    public MasterDto.KebersihanRes catatKebersihan(@PathVariable Long id, @Valid @RequestBody MasterDto.KebersihanReq r,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        return MasterDto.KebersihanRes.from(service.catatKebersihan(id, r.kondisi(), me.idStaff()));
    }

    @GetMapping("/{id}/kebersihan")
    public List<MasterDto.KebersihanRes> riwayatKebersihan(@PathVariable Long id) {
        return service.riwayatKebersihan(id).stream().map(MasterDto.KebersihanRes::from).toList();
    }
}
