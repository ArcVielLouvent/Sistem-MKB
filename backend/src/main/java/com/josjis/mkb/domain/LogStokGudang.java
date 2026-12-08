package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.TipeMutasi;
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

/** Riwayat keluar-masuk stok. Setiap perubahan stok tercatat di sini. */
@Entity
@Table(name = "log_stok_gudang")
@AttributeOverride(name = "id", column = @Column(name = "id_log"))
public class LogStokGudang extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_item", nullable = false)
    private ItemGudang item;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_staff", nullable = false)
    private Staff staff;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipe_mutasi", nullable = false, length = 10)
    private TipeMutasi tipeMutasi;

    @Column(nullable = false)
    private int jumlah;

    @Column(nullable = false)
    private LocalDate tanggal;

    protected LogStokGudang() {
    }

    public LogStokGudang(ItemGudang item, Staff staff, TipeMutasi tipeMutasi, int jumlah, LocalDate tanggal) {
        this.item = item;
        this.staff = staff;
        this.tipeMutasi = tipeMutasi;
        this.jumlah = jumlah;
        this.tanggal = tanggal;
    }

    /** catatLog(): memvalidasi isi log sebelum disimpan. */
    public void catatLog() {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah mutasi harus lebih dari 0");
        }
        if (tipeMutasi == null || item == null || staff == null) {
            throw new IllegalArgumentException("Log stok harus memiliki item, staff, dan tipe mutasi");
        }
        if (tanggal == null) {
            tanggal = LocalDate.now();
        }
    }

    public ItemGudang getItem() { return item; }

    public Staff getStaff() { return staff; }

    public TipeMutasi getTipeMutasi() { return tipeMutasi; }

    public int getJumlah() { return jumlah; }

    public LocalDate getTanggal() { return tanggal; }
}
