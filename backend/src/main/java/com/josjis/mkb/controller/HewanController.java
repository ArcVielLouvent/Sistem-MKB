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
@RequestMapping("/api/hewan")
public class HewanController {

    private final HewanService service;

    public HewanController(HewanService service) {
        this.service = service;
    }

    @GetMapping
    public List<MasterDto.HewanRes> daftar() {
        return service.daftar().stream().map(MasterDto.HewanRes::from).toList();
    }

    @GetMapping("/{id}")
    public MasterDto.HewanRes ambil(@PathVariable Long id) {
        return MasterDto.HewanRes.from(service.ambil(id));
    }

    /** Daftarkan hewan: spesies harus cocok dengan peruntukan kandang dan kapasitas masih ada. */
    @PostMapping
    @RequiresRole({ZOOKEEPER})
    @ResponseStatus(HttpStatus.CREATED)
    public MasterDto.HewanRes daftarkan(@Valid @RequestBody MasterDto.HewanReq r, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me)
            throws ZooException {
        return MasterDto.HewanRes.from(service.daftarkan(r.idSpesies(), r.idKandang(), r.namaHewan(), r.umur(), me.idStaff()));
    }

    @PutMapping("/{id}")
    @RequiresRole({ZOOKEEPER})
    public MasterDto.HewanRes ubah(@PathVariable Long id, @Valid @RequestBody MasterDto.HewanUpdate r,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        return MasterDto.HewanRes.from(service.ubah(id, r.namaHewan(), r.umur(), me.idStaff()));
    }

    @DeleteMapping("/{id}")
    @RequiresRole({ZOOKEEPER})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void nonaktifkan(@PathVariable Long id, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        service.nonaktifkan(id, me.idStaff());
    }

    @PostMapping("/{id}/pindah")
    @RequiresRole({ZOOKEEPER, DOKTER_HEWAN})
    public MasterDto.PindahRes pindah(@PathVariable Long id, @Valid @RequestBody MasterDto.PindahReq r,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) throws ZooException {
        return MasterDto.PindahRes.from(service.pindah(id, r.idKandangTujuan(), r.alasan(), me.idStaff()));
    }

    @PutMapping("/{id}/status")
    @RequiresRole({DOKTER_HEWAN})
    public MasterDto.HewanRes ubahStatus(@PathVariable Long id, @Valid @RequestBody MasterDto.StatusReq r,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) throws ZooException {
        return MasterDto.HewanRes.from(service.ubahStatus(id, r.status(), me.idStaff()));
    }

    @GetMapping("/{id}/riwayat-pindah")
    public List<MasterDto.PindahRes> riwayatPindah(@PathVariable Long id) {
        return service.riwayatPindah(id).stream().map(MasterDto.PindahRes::from).toList();
    }

    @PostMapping("/{id}/kondisi")
    @RequiresRole({ZOOKEEPER})
    @ResponseStatus(HttpStatus.CREATED)
    public MasterDto.KondisiRes catatKondisi(@PathVariable Long id, @Valid @RequestBody MasterDto.KondisiReq r,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        return MasterDto.KondisiRes.from(service.catatKondisi(id, r.tanggal(), r.nafsuMakan(), r.perilaku(), me.idStaff()));
    }

    @GetMapping("/{id}/kondisi")
    public List<MasterDto.KondisiRes> kondisi(@PathVariable Long id) {
        return service.kondisi(id).stream().map(MasterDto.KondisiRes::from).toList();
    }
}
