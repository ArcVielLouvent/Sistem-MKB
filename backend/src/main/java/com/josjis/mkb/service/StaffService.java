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

/** Manajemen staff, login, dan validasi peran. */
@Service
@Transactional(rollbackFor = Exception.class)
public class StaffService {

    private final StaffRepository repo;
    private final PasswordEncoder encoder;

    public StaffService(StaffRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    public Staff buat(RoleStaff role, String nama, String username, String passwordPolos)
            throws InvalidStateException {
        if (repo.existsByUsername(username)) {
            throw new InvalidStateException("Username '" + username + "' sudah dipakai");
        }
        return repo.save(Staff.buat(role, nama, username, encoder.encode(passwordPolos)));
    }

    @Transactional(readOnly = true)
    public List<Staff> daftar() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public Staff ambil(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Staff " + id + " tidak ditemukan"));
    }

    public Staff ubah(Long id, String nama, String passwordBaru) {
        Staff s = ambil(id);
        s.ubahProfil(nama);
        if (passwordBaru != null && !passwordBaru.isBlank()) {
            s.ubahPasswordHash(encoder.encode(passwordBaru));
        }
        return s;
    }

    public void hapus(Long id) {
        repo.delete(ambil(id));
        repo.flush();
    }

    /** login(): mengembalikan staff bila kredensial benar; pesan sengaja generik. */
    @Transactional(readOnly = true)
    public Staff login(String username, String passwordPolos) {
        Staff s = repo.findByUsername(username).orElse(null);
        if (s == null || !s.login(passwordPolos, encoder)) {
            throw new UnauthorizedException("Username atau password salah");
        }
        return s;
    }

    /** Memastikan staff dengan id tertentu ada dan berperan sesuai. */
    @Transactional(readOnly = true)
    public Staff wajibPeran(Long id, RoleStaff peran) throws InvalidStaffRoleException {
        Staff s = ambil(id);
        if (s.getRole() != peran) {
            throw new InvalidStaffRoleException("Staff " + s.getNama() + " berperan " + s.getRole()
                    + ", dibutuhkan " + peran);
        }
        return s;
    }

    public long jumlah() {
        return repo.count();
    }
}
