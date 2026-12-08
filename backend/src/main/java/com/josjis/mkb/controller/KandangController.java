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
@RequestMapping("/api/kandang")
public class KandangController {

    private final KandangService service;

    public KandangController(KandangService service) {
        this.service = service;
    }

    @PostMapping
    @RequiresRole({ADMIN, ZOOKEEPER})
    @ResponseStatus(HttpStatus.CREATED)
    public KandangDto.Response buat(@Valid @RequestBody KandangDto.Request req) {
        return KandangDto.Response.from(service.buat(req.zona(), req.kapasitasMaks(), req.statusKebersihan()));
    }

    @GetMapping
    @RequiresRole({ADMIN, ZOOKEEPER, DOKTER_HEWAN})
    public List<KandangDto.Response> daftar() {
        return service.daftar().stream().map(KandangDto.Response::from).toList();
    }

    @GetMapping("/{id}")
    @RequiresRole({ADMIN, ZOOKEEPER, DOKTER_HEWAN})
    public KandangDto.Response ambil(@PathVariable Long id) {
        return KandangDto.Response.from(service.ambil(id));
    }

    @PutMapping("/{id}")
    @RequiresRole({ADMIN, ZOOKEEPER})
    public KandangDto.Response ubah(@PathVariable Long id, @Valid @RequestBody KandangDto.Request req)
            throws InvalidStateException {
        return KandangDto.Response.from(service.ubah(id, req.zona(), req.kapasitasMaks(), req.statusKebersihan()));
    }

    @PutMapping("/{id}/kebersihan")
    @RequiresRole({ADMIN, ZOOKEEPER})
    public KandangDto.Response kebersihan(@PathVariable Long id, @Valid @RequestBody KandangDto.Kebersihan req) {
        return KandangDto.Response.from(service.updateKebersihan(id, req.statusKebersihan()));
    }

    @DeleteMapping("/{id}")
    @RequiresRole({ADMIN})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void hapus(@PathVariable Long id) {
        service.hapus(id);
    }
}
