package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.StatusTiket;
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
import java.time.LocalDateTime;

/**
 * Satu tiket fisik yang dipindai staf. kode_qr unik mencegah pemindaian ganda.
 * harga_satuan menyalin tarif saat transaksi supaya laporan lama tidak berubah saat tarif diganti.
 */
@Entity
@Table(name = "transaksi_tiket")
@AttributeOverride(name = "id", column = @Column(name = "id_transaksi"))
public class TransaksiTiket extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_staff", nullable = false)
    private Staff staff;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_jenis_tiket", nullable = false)
    private JenisTiket jenisTiket;

    @Column(name = "kode_qr", nullable = false, unique = true, length = 100)
    private String kodeQr;

    @Column(name = "waktu_scan")
    private LocalDateTime waktuScan;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_tiket", nullable = false, length = 15)
    private StatusTiket statusTiket;

    @Column(name = "harga_satuan", nullable = false, precision = 12, scale = 2)
    private BigDecimal hargaSatuan;

    protected TransaksiTiket() {
    }

    public TransaksiTiket(Staff staff, JenisTiket jenisTiket, String kodeQr) {
        this.staff = staff;
        this.jenisTiket = jenisTiket;
        this.kodeQr = kodeQr;
        this.statusTiket = StatusTiket.BELUM_DIPAKAI;
        this.hargaSatuan = jenisTiket.hitungHarga();
    }

    /** scanQR(): true bila tiket valid dan baru dipakai sekarang; false bila sudah terpakai/batal. */
    public boolean scanQR() {
        if (statusTiket != StatusTiket.BELUM_DIPAKAI) {
            return false;
        }
        this.waktuScan = LocalDateTime.now();
        this.statusTiket = StatusTiket.TERPAKAI;
        return true;
    }

    public void updateStatus(StatusTiket statusBaru) {
        if (statusBaru == null) {
            throw new IllegalArgumentException("Status tiket wajib diisi");
        }
        this.statusTiket = statusBaru;
    }

    public Staff getStaff() { return staff; }

    public JenisTiket getJenisTiket() { return jenisTiket; }

    public String getKodeQr() { return kodeQr; }

    public LocalDateTime getWaktuScan() { return waktuScan; }

    public StatusTiket getStatusTiket() { return statusTiket; }

    public BigDecimal getHargaSatuan() { return hargaSatuan; }
}
