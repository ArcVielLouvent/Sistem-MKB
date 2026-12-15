package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.StatusTiket;
import com.josjis.mkb.domain.kontrak.Diaudit;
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
import java.math.BigDecimal;
import java.time.Instant;

/** Transaksi tiket loket (offline) berdasarkan kode QR unik. Harga satuan disalin saat scan. Implements Diaudit. */
@Entity
@Table(name = "transaksi_tiket")
@AttributeOverride(name = "id", column = @Column(name = "id_transaksi"))
public class TransaksiTiket extends BaseEntity implements Diaudit {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_jenis_tiket", nullable = false)
    private JenisTiket jenisTiket;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_staff", nullable = false)
    private Staff staff;

    @Column(name = "kode_qr", nullable = false, unique = true, length = 100)
    private String kodeQr;

    @Column(name = "waktu_scan", nullable = false)
    private Instant waktuScan;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_tiket", nullable = false, length = 15)
    private StatusTiket statusTiket = StatusTiket.TERPAKAI;

    @Column(name = "harga_satuan", nullable = false, precision = 12, scale = 2)
    private BigDecimal hargaSatuan;

    protected TransaksiTiket() {
    }

    TransaksiTiket(JenisTiket jenisTiket, Staff staff, String kodeQr) {
        if (kodeQr == null || kodeQr.isBlank()) {
            throw new IllegalArgumentException("Kode QR wajib diisi");
        }
        this.jenisTiket = jenisTiket;
        this.staff = staff;
        this.kodeQr = kodeQr.trim();
        this.waktuScan = Instant.now();
        this.hargaSatuan = jenisTiket.hitungHarga();
    }

    /** Memindai QR: menandai TERPAKAI, mencatat waktu, menyalin tarif saat ini. */
    public boolean scanQR() {
        if (!jenisTiket.isAktif()) {
            throw new IllegalArgumentException("Jenis tiket " + jenisTiket.getNamaKategori() + " tidak aktif");
        }
        this.statusTiket = StatusTiket.TERPAKAI;
        this.waktuScan = Instant.now();
        this.hargaSatuan = jenisTiket.hitungHarga();
        return true;
    }

    /** Membatalkan transaksi (salah input atau refund). */
    public void batalkan() throws InvalidStateException {
        if (statusTiket == StatusTiket.DIBATALKAN) {
            throw new InvalidStateException("Transaksi tiket sudah dibatalkan");
        }
        this.statusTiket = StatusTiket.DIBATALKAN;
    }

    @Override
    public AuditLog keAuditLog() {
        return new AuditLog(staff, "CATAT_TIKET " + kodeQr, "TransaksiTiket", getId());
    }

    public JenisTiket getJenisTiket() { return jenisTiket; }

    public Staff getStaff() { return staff; }

    public String getKodeQr() { return kodeQr; }

    public Instant getWaktuScan() { return waktuScan; }

    public StatusTiket getStatusTiket() { return statusTiket; }

    public BigDecimal getHargaSatuan() { return hargaSatuan; }
}
