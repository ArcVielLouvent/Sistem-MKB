package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.StatusPakan;
import com.josjis.mkb.exception.InsufficientStockException;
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
import java.time.LocalDateTime;

/** Jadwal dan realisasi pemberian pakan per hewan. Realisasi memotong stok gudang. */
@Entity
@Table(name = "pemberian_pakan")
@AttributeOverride(name = "id", column = @Column(name = "id_pakan"))
public class PemberianPakan extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_hewan", nullable = false)
    private Hewan hewan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_item", nullable = false)
    private ItemGudang item;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_staff", nullable = false)
    private Staff staff;

    @Column(name = "waktu_pakan", nullable = false)
    private LocalDateTime waktuPakan;

    @Column(name = "jumlah_pakan", nullable = false)
    private int jumlahPakan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatusPakan status;

    protected PemberianPakan() {
    }

    public PemberianPakan(Hewan hewan, ItemGudang item, Staff staff, LocalDateTime waktuPakan, int jumlahPakan) {
        if (jumlahPakan <= 0) {
            throw new IllegalArgumentException("Jumlah pakan harus lebih dari 0");
        }
        this.hewan = hewan;
        this.item = item;
        this.staff = staff;
        this.waktuPakan = waktuPakan;
        this.jumlahPakan = jumlahPakan;
        this.status = StatusPakan.TERJADWAL;
    }

    /** catatPemberian(): menandai selesai dan mengurangi stok pakan. Hanya dari status TERJADWAL. */
    public void catatPemberian() throws InvalidStateException, InsufficientStockException {
        if (status != StatusPakan.TERJADWAL) {
            throw new InvalidStateException("Pemberian pakan berstatus " + status + ", tidak bisa diselesaikan");
        }
        item.kurangiStok(jumlahPakan);
        this.status = StatusPakan.SELESAI;
    }

    public void batalkan() throws InvalidStateException {
        if (status != StatusPakan.TERJADWAL) {
            throw new InvalidStateException("Hanya jadwal berstatus TERJADWAL yang dapat dibatalkan");
        }
        this.status = StatusPakan.BATAL;
    }

    public Hewan getHewan() { return hewan; }

    public ItemGudang getItem() { return item; }

    public Staff getStaff() { return staff; }

    public LocalDateTime getWaktuPakan() { return waktuPakan; }

    public int getJumlahPakan() { return jumlahPakan; }

    public StatusPakan getStatus() { return status; }
}
