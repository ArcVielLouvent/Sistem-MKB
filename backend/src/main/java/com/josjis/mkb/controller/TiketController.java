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
@RequiresRole({ADMIN})
public class TiketController {

    private final TiketService service;
    private final AuditService auditService;

    public TiketController(TiketService service, AuditService auditService) {
        this.service = service;
        this.auditService = auditService;
    }

    @GetMapping("/jenis-tiket")
    public List<TiketDto.JenisRes> daftarJenis() {
        return service.daftarJenis().stream().map(TiketDto.JenisRes::from).toList();
    }

    @PostMapping("/jenis-tiket")
    @ResponseStatus(HttpStatus.CREATED)
    public TiketDto.JenisRes buatJenis(@Valid @RequestBody TiketDto.JenisReq r, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        return TiketDto.JenisRes.from(service.buatJenis(r.namaKategori(), r.hargaTiket(), me.idStaff()));
    }

    @PutMapping("/jenis-tiket/{id}")
    public TiketDto.JenisRes ubahJenis(@PathVariable Long id, @Valid @RequestBody TiketDto.JenisUpdate r,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        return TiketDto.JenisRes.from(service.ubahJenis(id, r.namaKategori(), r.hargaTiket(), r.aktif(), me.idStaff()));
    }

    /** POST /transaksi-tiket (hanya Admin): QR sama ditolak 409, harga tarif disalin, status TERPAKAI. */
    @PostMapping("/transaksi-tiket")
    @ResponseStatus(HttpStatus.CREATED)
    public TiketDto.TransaksiRes catat(@Valid @RequestBody TiketDto.CatatReq r, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me)
            throws ZooException {
        return TiketDto.TransaksiRes.from(service.catat(r.idJenisTiket(), r.kodeQr(), me.idStaff()));
    }

    @GetMapping("/transaksi-tiket")
    public List<TiketDto.TransaksiRes> daftar() {
        return service.daftar().stream().map(TiketDto.TransaksiRes::from).toList();
    }

    @PostMapping("/transaksi-tiket/{id}/batal")
    public TiketDto.TransaksiRes batal(@PathVariable Long id, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me)
            throws ZooException {
        return TiketDto.TransaksiRes.from(service.batalkan(id, me.idStaff()));
    }

    @GetMapping("/laporan")
    public TiketDto.LaporanRes laporan(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dari,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate sampai) {
        return TiketDto.LaporanRes.from(service.laporan(dari, sampai));
    }

    @GetMapping("/audit-log")
    public List<TiketDto.AuditRes> audit(@RequestParam(defaultValue = "100") int limit) {
        return auditService.terbaru(limit).stream().map(TiketDto.AuditRes::from).toList();
    }
}
