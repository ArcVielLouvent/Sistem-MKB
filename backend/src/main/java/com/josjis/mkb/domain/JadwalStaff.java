package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.Shift;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

/** Pembagian shift staff pada kandang tertentu di tanggal tertentu. */
@Entity
@Table(name = "jadwal_staff")
@AttributeOverride(name = "id", column = @Column(name = "id_jadwal"))
public class JadwalStaff extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_staff", nullable = false)
    private Staff staff;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_kandang", nullable = false)
    private Kandang kandang;

    @Column(nullable = false)
    private LocalDate tanggal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Shift shift;

    protected JadwalStaff() {
    }

    /** buatJadwal(): factory yang memvalidasi data jadwal. */
    public static JadwalStaff buatJadwal(Staff staff, Kandang kandang, LocalDate tanggal, Shift shift) {
        if (tanggal == null || shift == null) {
            throw new IllegalArgumentException("Tanggal dan shift wajib diisi");
        }
        JadwalStaff j = new JadwalStaff();
        j.staff = staff;
        j.kandang = kandang;
        j.tanggal = tanggal;
        j.shift = shift;
        return j;
    }

    public void ubahJadwal(Kandang kandangBaru, LocalDate tanggalBaru, Shift shiftBaru) {
        if (tanggalBaru == null || shiftBaru == null) {
            throw new IllegalArgumentException("Tanggal dan shift wajib diisi");
        }
        this.kandang = kandangBaru;
        this.tanggal = tanggalBaru;
        this.shift = shiftBaru;
    }

    public Staff getStaff() { return staff; }

    public Kandang getKandang() { return kandang; }

    public LocalDate getTanggal() { return tanggal; }

    public Shift getShift() { return shift; }
}
