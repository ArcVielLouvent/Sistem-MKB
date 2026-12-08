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
 * Kelas induk pengguna internal (INHERITANCE). Satu tabel "staff" dengan kolom diskriminator "role"
 * (SINGLE_TABLE) sesuai ERD. Subclass: Admin, Zookeeper, DokterHewan, StaffGudang.
 */
@Entity
@Table(name = "staff")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "role", discriminatorType = DiscriminatorType.STRING, length = 20)
@AttributeOverride(name = "id", column = @Column(name = "id_staff"))
public abstract class Staff extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String nama;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /** Hash BCrypt, bukan password polos. */
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    protected Staff() {
    }

    protected Staff(String nama, String username, String passwordHash) {
        this.nama = nama;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    /** Factory: membuat subclass yang sesuai peran (POLYMORPHISM). */
    public static Staff buat(RoleStaff role, String nama, String username, String passwordHash) {
        return switch (role) {
            case ADMIN -> new Admin(nama, username, passwordHash);
            case ZOOKEEPER -> new Zookeeper(nama, username, passwordHash);
            case DOKTER_HEWAN -> new DokterHewan(nama, username, passwordHash);
            case STAFF_GUDANG -> new StaffGudang(nama, username, passwordHash);
        };
    }

    /** Peran dari subclass (juga nilai diskriminator). */
    public abstract RoleStaff getRole();

    /** Daftar kemampuan/use case milik peran ini (diambil dari method tiap subclass di class diagram). */
    public abstract Set<String> getHakAkses();

    /** login(): true bila password cocok dengan hash. */
    public boolean login(String passwordPolos, PasswordEncoder encoder) {
        return passwordPolos != null && encoder.matches(passwordPolos, passwordHash);
    }

    /** logout(): API bersifat stateless (token), jadi cukup menandai sukses; klien membuang token. */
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

    public String getNama() { return nama; }

    public String getUsername() { return username; }
}
