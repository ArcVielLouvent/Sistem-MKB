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
public class PakanController {

    private final PakanService service;

    public PakanController(PakanService service) {
        this.service = service;
    }

    @GetMapping("/template-makan")
    @RequiresRole({ZOOKEEPER, ADMIN})
    public List<PakanDto.TemplateRes> daftarTemplate() {
        return service.daftarTemplate().stream().map(PakanDto.TemplateRes::from).toList();
    }

    @PostMapping("/template-makan")
    @RequiresRole({KOORDINATOR_ZOOKEEPER})
    @ResponseStatus(HttpStatus.CREATED)
    public PakanDto.TemplateRes buatTemplate(@Valid @RequestBody PakanDto.TemplateReq r,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) throws ZooException {
        return PakanDto.TemplateRes.from(service.buatTemplate(r.idSpesies(), r.idItem(), r.jamMakan(), r.takaranPerEkor(), me.idStaff()));
    }

    @PutMapping("/template-makan/{id}")
    @RequiresRole({KOORDINATOR_ZOOKEEPER})
    public PakanDto.TemplateRes ubahTemplate(@PathVariable Long id, @Valid @RequestBody PakanDto.TemplateUpdate r,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        return PakanDto.TemplateRes.from(service.ubahTemplate(id, r.idItem(), r.jamMakan(), r.takaranPerEkor(), me.idStaff()));
    }

    @DeleteMapping("/template-makan/{id}")
    @RequiresRole({KOORDINATOR_ZOOKEEPER})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void hapusTemplate(@PathVariable Long id, @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        service.hapusTemplate(id, me.idStaff());
    }

    /** Membuat tugas makan harian secara manual (job otomatis jalan tiap 00:00). */
    @PostMapping("/tugas-makan/generate")
    @RequiresRole({KOORDINATOR_ZOOKEEPER})
    public PakanDto.GenerateRes generate(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tanggal,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        LocalDate t = tanggal == null ? LocalDate.now() : tanggal;
        return new PakanDto.GenerateRes(t, service.generateHarian(t, me.idStaff()));
    }

    @GetMapping("/tugas-makan")
    @RequiresRole({ZOOKEEPER})
    public List<PakanDto.TugasRes> tugasHari(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tanggal,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) {
        return service.tugasHari(tanggal == null ? LocalDate.now() : tanggal, me.idStaff()).stream().map(PakanDto.TugasRes::from).toList();
    }

    @PostMapping("/tugas-makan/{id}/beri")
    @RequiresRole({ZOOKEEPER})
    public PakanDto.TugasRes beri(@PathVariable Long id, @Valid @RequestBody PakanDto.BeriReq r,
            @RequestAttribute(AuthInterceptor.ATTR_PRINCIPAL) AuthPrincipal me) throws ZooException {
        return PakanDto.TugasRes.from(service.beri(id, r.jumlahDiberikan(), r.sisa(), me.idStaff()));
    }

    @GetMapping("/laporan-harian")
    @RequiresRole({KOORDINATOR_ZOOKEEPER})
    public PakanDto.RingkasanRes laporanHarian(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tanggal) {
        return PakanDto.RingkasanRes.from(service.laporanHarian(tanggal == null ? LocalDate.now() : tanggal));
    }
}
