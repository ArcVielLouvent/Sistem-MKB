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
public class KesehatanController {

    private final KesehatanService service;

    public KesehatanController(KesehatanService service) {
        this.service = service;
    }

    @GetMapping("/jadwal-periksa")
    @RequiresRole({DOKTER_HEWAN, ZOOKEEPER, ADMIN})
    public List<KesehatanDto.JadwalRes> daftarJadwal(@RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        return service.daftarJadwal(me.idStaff()).stream().map(KesehatanDto.JadwalRes::from).toList();
    }

    @PostMapping("/jadwal-periksa")
    @RequiresRole({DOKTER_HEWAN})
    @ResponseStatus(HttpStatus.CREATED)
    public KesehatanDto.JadwalRes jadwalkan(@Valid @RequestBody KesehatanDto.JadwalReq r,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) throws ZooException {
        return KesehatanDto.JadwalRes.from(service.jadwalkan(r.idHewan(), r.tanggal(), r.jenis(), me.idStaff()));
    }

    @PutMapping("/jadwal-periksa/{id}/batal")
    @RequiresRole({DOKTER_HEWAN})
    public KesehatanDto.JadwalRes batalkan(@PathVariable Long id, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me)
            throws ZooException {
        return KesehatanDto.JadwalRes.from(service.batalkan(id, me.idStaff()));
    }

    /** Alur: spesies harus dalam spesialisasi dokter (409 bila tidak); status hewan diperbarui; sarankanKarantina bila menular. */
    @PostMapping("/rekam-medis")
    @RequiresRole({DOKTER_HEWAN})
    @ResponseStatus(HttpStatus.CREATED)
    public KesehatanDto.RekamRes catat(@Valid @RequestBody KesehatanDto.RekamReq r, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me)
            throws ZooException {
        List<KesehatanService.PemakaianReq> obat = r.obat() == null ? List.of()
                : r.obat().stream().map(o -> new KesehatanService.PemakaianReq(o.idItem(), o.dosis(), o.jumlah())).toList();
        var hasil = service.catatRekam(r.idHewan(), r.idJadwal(), r.jenis(), r.diagnosis(), r.tindakan(), r.namaVaksin(),
                r.statusBaru(), obat, me.idStaff());
        return KesehatanDto.RekamRes.from(hasil.rekam(), hasil.sarankanKarantina());
    }

    @GetMapping("/rekam-medis")
    @RequiresRole({DOKTER_HEWAN, ZOOKEEPER, ADMIN})
    public List<KesehatanDto.RekamRes> riwayat(@RequestParam(required = false) Long idHewan) {
        return service.riwayat(idHewan).stream().map(r -> KesehatanDto.RekamRes.from(r, r.getHewan().perluIsolasi())).toList();
    }
}
