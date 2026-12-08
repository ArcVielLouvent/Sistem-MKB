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
@RequestMapping("/api/pemberian-pakan")
public class PemberianPakanController {

    private final PemberianPakanService service;

    public PemberianPakanController(PemberianPakanService service) {
        this.service = service;
    }

    @PostMapping
    @RequiresRole({ADMIN, ZOOKEEPER})
    @ResponseStatus(HttpStatus.CREATED)
    public PemberianPakanDto.Response jadwalkan(@Valid @RequestBody PemberianPakanDto.Request req)
            throws InvalidStaffRoleException, InvalidItemTypeException {
        return PemberianPakanDto.Response.from(service.jadwalkan(req));
    }

    @GetMapping
    @RequiresRole({ADMIN, ZOOKEEPER})
    public List<PemberianPakanDto.Response> daftar(@RequestParam(required = false) StatusPakan status,
            @RequestParam(required = false) Long idHewan) {
        return service.daftar(status, idHewan).stream().map(PemberianPakanDto.Response::from).toList();
    }

    @GetMapping("/{id}")
    @RequiresRole({ADMIN, ZOOKEEPER})
    public PemberianPakanDto.Response ambil(@PathVariable Long id) {
        return PemberianPakanDto.Response.from(service.ambil(id));
    }

    /** Zookeeper menyelesaikan pemberian pakan: stok gudang otomatis berkurang (relasi include). */
    @PostMapping("/{id}/selesai")
    @RequiresRole({ZOOKEEPER})
    public PemberianPakanDto.Response selesai(@PathVariable Long id, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me)
            throws InvalidStateException, InsufficientStockException {
        return PemberianPakanDto.Response.from(service.selesaikan(id, me.idStaff()));
    }

    @PostMapping("/{id}/batal")
    @RequiresRole({ADMIN, ZOOKEEPER})
    public PemberianPakanDto.Response batal(@PathVariable Long id) throws InvalidStateException {
        return PemberianPakanDto.Response.from(service.batalkan(id));
    }
}
