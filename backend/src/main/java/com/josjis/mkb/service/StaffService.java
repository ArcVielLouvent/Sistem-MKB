package com.josjis.mkb.service;

import com.josjis.mkb.domain.DokterHewan;
import com.josjis.mkb.domain.Spesies;
import com.josjis.mkb.domain.Staff;
import com.josjis.mkb.domain.enums.RoleStaff;
import com.josjis.mkb.exception.InvalidStaffRoleException;
import com.josjis.mkb.exception.InvalidStateException;
import com.josjis.mkb.exception.ResourceNotFoundException;
import com.josjis.mkb.exception.UnauthorizedException;
import com.josjis.mkb.repository.SpesiesRepository;
import com.josjis.mkb.repository.StaffRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.hibernate.Hibernate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Akun staf: login, CRUD oleh Admin, perubahan peran, spesialisasi dokter. */
@Service
@Transactional(rollbackFor = Exception.class)
public class StaffService {

    private final StaffRepository repo;
    private final SpesiesRepository spesiesRepo;
    private final PasswordEncoder encoder;
    private final AuditService audit;

    public StaffService(StaffRepository repo, SpesiesRepository spesiesRepo, PasswordEncoder encoder, AuditService audit) {
        this.repo = repo;
        this.spesiesRepo = spesiesRepo;
        this.encoder = encoder;
        this.audit = audit;
    }

    /** Pesan galat sengaja generik agar tidak membocorkan apakah username ada. */
    @Transactional(readOnly = true)
    public Staff login(String username, String password) {
        Staff s = repo.findByUsername(username).orElseThrow(() -> new UnauthorizedException("Username atau password salah"));
        if (!s.login(password, encoder)) {
            throw new UnauthorizedException("Username atau password salah");
        }
        return (Staff) Hibernate.unproxy(s);
    }

    @Transactional(readOnly = true)
    public Staff ambil(Long id) {
        return (Staff) Hibernate.unproxy(repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Staff " + id + " tidak ditemukan")));
    }

    /** Mengambil staff sebagai subclass tertentu (membuka proxy Hibernate dulu agar cast aman). */
    @Transactional(readOnly = true)
    public <T extends Staff> T ambilSebagai(Long id, Class<T> tipe) throws InvalidStaffRoleException {
        Staff s = ambil(id);
        if (!tipe.isInstance(s)) {
            throw new InvalidStaffRoleException("Staff " + s.getNama() + " (" + s.getRole() + ") tidak berwenang untuk aksi ini");
        }
        return tipe.cast(s);
    }

    @Transactional(readOnly = true)
    public List<Staff> daftar() {
        return repo.findAllByOrderByNamaAsc();
    }

    @Transactional(readOnly = true)
    public long jumlah() {
        return repo.count();
    }

    public Staff buat(RoleStaff role, String nama, String username, String password, Long idPembuat) throws InvalidStateException {
        if (repo.existsByUsername(username)) {
            throw new InvalidStateException("Username '" + username + "' sudah dipakai");
        }
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password minimal 8 karakter");
        }
        Staff s = repo.save(Staff.buat(role, nama, username, encoder.encode(password)));
        audit.catat(idPembuat, "BUAT_AKUN " + username + " (" + role + ")", "Staff", s.getId());
        return s;
    }

    public Staff ubah(Long id, String nama, String passwordBaru, RoleStaff roleBaru, Long idAdmin) {
        Staff s = ambil(id);
        s.ubahProfil(nama);
        if (passwordBaru != null && !passwordBaru.isBlank()) {
            if (passwordBaru.length() < 8) {
                throw new IllegalArgumentException("Password minimal 8 karakter");
            }
            s.ubahPasswordHash(encoder.encode(passwordBaru));
        }
        if (roleBaru != null && roleBaru != s.getRole()) {
            repo.flush();
            repo.ubahRole(id, roleBaru.name());
            audit.catat(idAdmin, "UBAH_ROLE " + s.getUsername() + " -> " + roleBaru, "Staff", id);
            return ambil(id);
        }
        audit.catat(idAdmin, "UBAH_AKUN " + s.getUsername(), "Staff", id);
        return s;
    }

    public Staff aturAktif(Long id, boolean aktif, Long idAdmin) throws InvalidStateException {
        Staff s = ambil(id);
        if (!aktif && id.equals(idAdmin)) {
            throw new InvalidStateException("Admin tidak boleh menonaktifkan akunnya sendiri");
        }
        s.setAktif(aktif);
        audit.catat(idAdmin, (aktif ? "AKTIFKAN_AKUN " : "NONAKTIFKAN_AKUN ") + s.getUsername(), "Staff", id);
        return s;
    }

    /** Menetapkan spesialisasi dokter hewan (daftar spesies yang boleh ditanganinya). */
    public DokterHewan aturSpesialisasi(Long idDokter, List<Long> idSpesies, Long idAdmin) throws InvalidStaffRoleException {
        DokterHewan d = ambilSebagai(idDokter, DokterHewan.class);
        Set<Spesies> baru = new HashSet<>();
        for (Long sid : idSpesies) {
            baru.add(spesiesRepo.findById(sid).orElseThrow(() -> new ResourceNotFoundException("Spesies " + sid + " tidak ditemukan")));
        }
        d.setSpesialisasi(baru);
        audit.catat(idAdmin, "ATUR_SPESIALISASI " + d.getUsername() + " (" + baru.size() + " spesies)", "Staff", idDokter);
        return d;
    }
}
