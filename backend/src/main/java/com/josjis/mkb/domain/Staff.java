package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.RoleStaff;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import java.util.Set;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * ABSTRACT class induk semua pengguna internal. Satu tabel "staff" dengan kolom diskriminator "role" (SINGLE_TABLE).
 * Atribut private (ENCAPSULATION); passwordHash hanya bisa dipakai lewat login() dan ubahPasswordHash().
 * Pewarisan: Admin, Zookeeper (diturunkan KoordinatorZookeeper), StafGudang (diturunkan KepalaGudang), DokterHewan.
 */
@Entity
@Table(name = "staff")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "role", discriminatorType = DiscriminatorType.STRING, length = 25)
@AttributeOverride(name = "id", column = @Column(name = "id_staff"))
public abstract class Staff extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String nama;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /** Hash BCrypt, bukan password polos. */
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private boolean aktif = true;

    protected Staff() {
    }

    protected Staff(String nama, String username, String passwordHash) {
        this.nama = nama;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    /** Factory: membuat subclass sesuai peran (POLYMORPHISM). */
    public static Staff buat(RoleStaff role, String nama, String username, String passwordHash) {
        return switch (role) {
            case ADMIN -> new Admin(nama, username, passwordHash);
            case KOORDINATOR_ZOOKEEPER -> new KoordinatorZookeeper(nama, username, passwordHash);
            case ZOOKEEPER -> new Zookeeper(nama, username, passwordHash);
            case DOKTER_HEWAN -> new DokterHewan(nama, username, passwordHash);
            case STAF_GUDANG -> new StafGudang(nama, username, passwordHash);
            case KEPALA_GUDANG -> new KepalaGudang(nama, username, passwordHash);
        };
    }

    /** Peran dari subclass (juga nilai diskriminator). */
    public abstract RoleStaff getRole();

    /** Daftar kemampuan/use case milik peran ini. */
    public abstract Set<String> getHakAkses();

    /** login(): true bila akun aktif dan password cocok dengan hash. */
    public final boolean login(String passwordPolos, PasswordEncoder encoder) {
        return aktif && passwordPolos != null && encoder.matches(passwordPolos, passwordHash);
    }

    /** logout(): API stateless (token), jadi cukup menandai sukses; klien membuang token. */
    public boolean logout() {
        return true;
    }

    public void ubahProfil(String namaBaru) {
        if (namaBaru != null && !namaBaru.isBlank()) {
            this.nama = namaBaru;
        }
    }

    public void ubahPasswordHash(String hashBaru) {
        this.passwordHash = hashBaru;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public boolean bisaSebagai(RoleStaff peran) {
        return getRole().bisaSebagai(peran);
    }

    public String getNama() { return nama; }

    public String getUsername() { return username; }

    public boolean isAktif() { return aktif; }
}
