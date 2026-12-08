package com.josjis.mkb.service;

import com.josjis.mkb.domain.*;
import com.josjis.mkb.domain.enums.*;
import com.josjis.mkb.dto.*;
import com.josjis.mkb.exception.*;
import com.josjis.mkb.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(rollbackFor = Exception.class)
public class TransaksiTiketService {

    private final TransaksiTiketRepository repo;
    private final JenisTiketService jenisService;
    private final StaffService staffService;

    public TransaksiTiketService(TransaksiTiketRepository repo, JenisTiketService jenisService,
            StaffService staffService) {
        this.repo = repo;
        this.jenisService = jenisService;
        this.staffService = staffService;
    }

    /** Mencatat tiket fisik yang dipindai: kode QR yang sama tidak bisa dipindai dua kali. */
    public TransaksiTiket catat(TiketDto.CatatRequest req, Long idStaff) throws TicketAlreadyUsedException {
        if (repo.existsByKodeQr(req.kodeQr())) {
            throw new TicketAlreadyUsedException("Kode QR " + req.kodeQr() + " sudah pernah dipindai");
        }
        JenisTiket jenis = jenisService.ambil(req.idJenisTiket());
        TransaksiTiket t = new TransaksiTiket(staffService.ambil(idStaff), jenis, req.kodeQr());
        if (!t.scanQR()) {
            throw new TicketAlreadyUsedException("Tiket tidak dapat dipindai");
        }
        return repo.save(t);
    }

    /** Membatalkan transaksi (misalnya salah input/refund); tidak lagi dihitung di laporan. */
    public TransaksiTiket batalkan(Long id) throws InvalidStateException {
        TransaksiTiket t = ambil(id);
        if (t.getStatusTiket() == StatusTiket.BATAL) {
            throw new InvalidStateException("Transaksi sudah dibatalkan");
        }
        t.updateStatus(StatusTiket.BATAL);
        return t;
    }

    @Transactional(readOnly = true)
    public List<TransaksiTiket> daftar() {
        return repo.findAllByOrderByIdDesc();
    }

    @Transactional(readOnly = true)
    public TransaksiTiket ambil(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Transaksi tiket " + id + " tidak ditemukan"));
    }
}
