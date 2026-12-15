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
public class JadwalController {

    private final PenjadwalanService service;

    public JadwalController(PenjadwalanService service) {
        this.service = service;
    }

    @GetMapping("/jadwal-jaga/saya")
    @RequiresRole({ZOOKEEPER, DOKTER_HEWAN})
    public List<JadwalDto.Res> saya(@RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        return service.saya(me.idStaff()).stream().map(JadwalDto.Res::from).toList();
    }

    @GetMapping("/jadwal-jaga")
    @RequiresRole({KOORDINATOR_ZOOKEEPER, ADMIN})
    public List<JadwalDto.Res> rentang(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dari,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate sampai) {
        LocalDate d = dari == null ? LocalDate.now() : dari;
        LocalDate s = sampai == null ? d.plusDays(30) : sampai;
        return service.rentang(d, s).stream().map(JadwalDto.Res::from).toList();
    }

    /** Koordinator menyusun jadwal zookeeper, Admin menyusun jadwal dokter (diperiksa di service). */
    @PostMapping("/jadwal-jaga")
    @RequiresRole({KOORDINATOR_ZOOKEEPER, ADMIN})
    @ResponseStatus(HttpStatus.CREATED)
    public JadwalDto.Res susun(@Valid @RequestBody JadwalDto.Req r, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me)
            throws ZooException {
        return JadwalDto.Res.from(service.susun(me.idStaff(), r.idStaff(), r.tanggal(), r.shift()));
    }

    @DeleteMapping("/jadwal-jaga/{id}")
    @RequiresRole({KOORDINATOR_ZOOKEEPER, ADMIN})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void hapus(@PathVariable Long id, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        service.hapus(id, me.idStaff());
    }

    @PostMapping("/tukar-shift")
    @RequiresRole({ZOOKEEPER})
    @ResponseStatus(HttpStatus.CREATED)
    public JadwalDto.TukarRes ajukanTukar(@Valid @RequestBody JadwalDto.TukarReq r, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me)
            throws ZooException {
        return JadwalDto.TukarRes.from(service.ajukanTukar(r.idJadwal(), me.idStaff()));
    }

    @GetMapping("/tukar-shift")
    @RequiresRole({KOORDINATOR_ZOOKEEPER})
    public List<JadwalDto.TukarRes> daftarTukar(@RequestParam(required = false) StatusTukarShift status) {
        return service.daftarTukar(status).stream().map(JadwalDto.TukarRes::from).toList();
    }

    @GetMapping("/tukar-shift/saya")
    @RequiresRole({ZOOKEEPER})
    public List<JadwalDto.TukarRes> tukarSaya(@RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        return service.tukarSaya(me.idStaff()).stream().map(JadwalDto.TukarRes::from).toList();
    }

    @PutMapping("/tukar-shift/{id}/setuju")
    @RequiresRole({KOORDINATOR_ZOOKEEPER})
    public JadwalDto.TukarRes setuju(@PathVariable Long id, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) throws ZooException {
        return JadwalDto.TukarRes.from(service.putuskanTukar(id, true, me.idStaff()));
    }

    @PutMapping("/tukar-shift/{id}/tolak")
    @RequiresRole({KOORDINATOR_ZOOKEEPER})
    public JadwalDto.TukarRes tolak(@PathVariable Long id, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) throws ZooException {
        return JadwalDto.TukarRes.from(service.putuskanTukar(id, false, me.idStaff()));
    }
}
