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
@RequestMapping("/api/permintaan")
public class PermintaanController {

    private final PermintaanService service;

    public PermintaanController(PermintaanService service) {
        this.service = service;
    }

    private static List<PermintaanService.BarisMinta> baris(GudangDto.PermintaanReq r) {
        return r.items().stream().map(b -> new PermintaanService.BarisMinta(b.idItem(), b.jumlah())).toList();
    }

    @GetMapping
    @RequiresRole({STAF_GUDANG, KOORDINATOR_ZOOKEEPER, ADMIN})
    public List<GudangDto.PermintaanRes> daftar(@RequestParam(required = false) StatusPermintaan status) {
        return service.daftar(status).stream().map(GudangDto.PermintaanRes::from).toList();
    }

    @GetMapping("/saya")
    @RequiresRole({ZOOKEEPER, DOKTER_HEWAN})
    public List<GudangDto.PermintaanRes> saya(@RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        return service.saya(me.idStaff()).stream().map(GudangDto.PermintaanRes::from).toList();
    }

    @GetMapping("/{id}")
    public GudangDto.PermintaanRes ambil(@PathVariable Long id) {
        return GudangDto.PermintaanRes.from(service.ambil(id));
    }

    @PostMapping("/pakan")
    @RequiresRole({ZOOKEEPER})
    @ResponseStatus(HttpStatus.CREATED)
    public GudangDto.PermintaanRes ajukanPakan(@Valid @RequestBody GudangDto.PermintaanReq r,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) throws ZooException {
        return GudangDto.PermintaanRes.from(service.ajukan(JenisItem.PAKAN, baris(r), me.idStaff()));
    }

    @PostMapping("/obat")
    @RequiresRole({DOKTER_HEWAN})
    @ResponseStatus(HttpStatus.CREATED)
    public GudangDto.PermintaanRes ajukanObat(@Valid @RequestBody GudangDto.PermintaanReq r,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) throws ZooException {
        return GudangDto.PermintaanRes.from(service.ajukan(JenisItem.OBAT, baris(r), me.idStaff()));
    }

    /** Pakan disetujui Koordinator, obat disetujui Kepala Gudang (peran penyetuju diperiksa di domain). */
    @PutMapping("/{id}/setuju")
    @RequiresRole({KOORDINATOR_ZOOKEEPER, KEPALA_GUDANG})
    public GudangDto.PermintaanRes setuju(@PathVariable Long id, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me)
            throws ZooException {
        return GudangDto.PermintaanRes.from(service.putuskan(id, true, null, me.idStaff()));
    }

    @PutMapping("/{id}/tolak")
    @RequiresRole({KOORDINATOR_ZOOKEEPER, KEPALA_GUDANG})
    public GudangDto.PermintaanRes tolak(@PathVariable Long id, @Valid @RequestBody GudangDto.TolakReq r,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) throws ZooException {
        return GudangDto.PermintaanRes.from(service.putuskan(id, false, r.alasan(), me.idStaff()));
    }

    @PostMapping("/{id}/serahkan")
    @RequiresRole({STAF_GUDANG})
    public GudangDto.PermintaanRes serahkan(@PathVariable Long id, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me)
            throws ZooException {
        return GudangDto.PermintaanRes.from(service.serahkan(id, me.idStaff()));
    }

    @PostMapping("/{id}/terima")
    @RequiresRole({ZOOKEEPER, DOKTER_HEWAN})
    public GudangDto.PermintaanRes terima(@PathVariable Long id, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me)
            throws ZooException {
        return GudangDto.PermintaanRes.from(service.terima(id, me.idStaff()));
    }

    @PostMapping("/{id}/kembalikan")
    @RequiresRole({ZOOKEEPER, DOKTER_HEWAN})
    public GudangDto.PermintaanRes kembalikan(@PathVariable Long id, @Valid @RequestBody GudangDto.KembalikanReq r,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) throws ZooException {
        return GudangDto.PermintaanRes.from(service.kembalikan(id, r.sisa(), me.idStaff()));
    }

    @PostMapping("/{id}/terima-kembali")
    @RequiresRole({STAF_GUDANG})
    public GudangDto.PermintaanRes terimaKembali(@PathVariable Long id, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me)
            throws ZooException {
        return GudangDto.PermintaanRes.from(service.terimaKembali(id, me.idStaff()));
    }

    @PostMapping("/{id}/selesai")
    @RequiresRole({ZOOKEEPER, DOKTER_HEWAN})
    public GudangDto.PermintaanRes selesai(@PathVariable Long id, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me)
            throws ZooException {
        return GudangDto.PermintaanRes.from(service.selesai(id, me.idStaff()));
    }
}
