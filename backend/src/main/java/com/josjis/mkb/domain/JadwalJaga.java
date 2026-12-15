package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.Shift;
import com.josjis.mkb.domain.kontrak.Terjadwal;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Jadwal jaga staf. Implements Terjadwal. Permintaan tukar shift adalah KOMPOSISI. */
@Entity
@Table(name = "jadwal_jaga")
@AttributeOverride(name = "id", column = @Column(name = "id_jadwal"))
public class JadwalJaga extends BaseEntity implements Terjadwal {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_staff", nullable = false)
    private Staff staff;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_penyusun", nullable = false)
    private Staff penyusun;

    @Column(nullable = false)
    private LocalDate tanggal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Shift shift;

    @OneToMany(mappedBy = "jadwal", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TukarShift> tukarShift = new ArrayList<>();

    protected JadwalJaga() {
    }

    JadwalJaga(Staff staff, Staff penyusun, LocalDate tanggal, Shift shift) {
        this.staff = staff;
        this.penyusun = penyusun;
        this.tanggal = tanggal;
        this.shift = shift;
    }

    public TukarShift ajukanTukar(Staff pengaju) {
        TukarShift t = new TukarShift(this, pengaju);
        tukarShift.add(t);
        return t;
    }

    /** true bila ada tukar shift yang sudah disetujui (pengaju dibebaskan dari shift ini). */
    public boolean dibebaskan() {
        return tukarShift.stream().anyMatch(TukarShift::isDisetujui);
    }

    @Override
    public LocalDate getTanggal() { return tanggal; }

    public Staff getStaff() { return staff; }

    public Staff getPenyusun() { return penyusun; }

    public Shift getShift() { return shift; }

    public List<TukarShift> getTukarShift() { return tukarShift; }
}
