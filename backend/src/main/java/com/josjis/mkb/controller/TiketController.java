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
@RequestMapping("/api")
@RequiresRole({ADMIN})
public class TiketController {

    private final JenisTiketService jenisService;
    private final TransaksiTiketService transaksiService;

    public TiketController(JenisTiketService jenisService, TransaksiTiketService transaksiService) {
        this.jenisService = jenisService;
        this.transaksiService = transaksiService;
    }

    @PostMapping("/jenis-tiket")
    @ResponseStatus(HttpStatus.CREATED)
    public TiketDto.JenisResponse buatJenis(@Valid @RequestBody TiketDto.JenisRequest req) {
        return TiketDto.JenisResponse.from(jenisService.buat(req));
    }

    @GetMapping("/jenis-tiket")
    public List<TiketDto.JenisResponse> daftarJenis() {
        return jenisService.daftar().stream().map(TiketDto.JenisResponse::from).toList();
    }

    @PutMapping("/jenis-tiket/{id}")
    public TiketDto.JenisResponse ubahJenis(@PathVariable Long id, @Valid @RequestBody TiketDto.JenisRequest req) {
        return TiketDto.JenisResponse.from(jenisService.ubah(id, req));
    }

    @DeleteMapping("/jenis-tiket/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void hapusJenis(@PathVariable Long id) {
        jenisService.hapus(id);
    }

    @PostMapping("/transaksi-tiket")
    @ResponseStatus(HttpStatus.CREATED)
    public TiketDto.TransaksiResponse catat(@Valid @RequestBody TiketDto.CatatRequest req, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me)
            throws TicketAlreadyUsedException {
        return TiketDto.TransaksiResponse.from(transaksiService.catat(req, me.idStaff()));
    }

    @GetMapping("/transaksi-tiket")
    public List<TiketDto.TransaksiResponse> daftarTransaksi() {
        return transaksiService.daftar().stream().map(TiketDto.TransaksiResponse::from).toList();
    }

    @PostMapping("/transaksi-tiket/{id}/batal")
    public TiketDto.TransaksiResponse batal(@PathVariable Long id) throws InvalidStateException {
        return TiketDto.TransaksiResponse.from(transaksiService.batalkan(id));
    }
}
