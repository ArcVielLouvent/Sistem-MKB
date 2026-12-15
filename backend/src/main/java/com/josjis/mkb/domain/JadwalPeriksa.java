package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.JenisPemeriksaan;
import com.josjis.mkb.domain.enums.StatusJadwalPeriksa;
import com.josjis.mkb.domain.kontrak.Terjadwal;
import com.josjis.mkb.exception.InvalidStateException;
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

/** Jadwal pemeriksaan/vaksinasi hewan oleh dokter. Implements Terjadwal. */
@Entity
@Table(name = "jadwal_periksa")
@AttributeOverride(name = "id", column = @Column(name = "id_periksa"))
public class JadwalPeriksa extends BaseEntity implements Terjadwal {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_hewan", nullable = false)
    private Hewan hewan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_dokter", nullable = false)
    private Staff dokter;

    @Column(nullable = false)
    private LocalDate tanggal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private JenisPemeriksaan jenis;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatusJadwalPeriksa status = StatusJadwalPeriksa.TERJADWAL;

    protected JadwalPeriksa() {
    }

    public JadwalPeriksa(Hewan hewan, Staff dokter, LocalDate tanggal, JenisPemeriksaan jenis) {
        this.hewan = hewan;
        this.dokter = dokter;
        this.tanggal = tanggal;
        this.jenis = jenis;
    }

    public void selesai() throws InvalidStateException {
        if (status != StatusJadwalPeriksa.TERJADWAL) {
            throw new InvalidStateException("Jadwal pemeriksaan sudah " + status);
        }
        this.status = StatusJadwalPeriksa.SELESAI;
    }

    public void batalkan() throws InvalidStateException {
        if (status != StatusJadwalPeriksa.TERJADWAL) {
            throw new InvalidStateException("Jadwal pemeriksaan sudah " + status);
        }
        this.status = StatusJadwalPeriksa.DIBATALKAN;
    }

    @Override
    public LocalDate getTanggal() { return tanggal; }

    public Hewan getHewan() { return hewan; }

    public Staff getDokter() { return dokter; }

    public JenisPemeriksaan getJenis() { return jenis; }

    public StatusJadwalPeriksa getStatus() { return status; }
}
