package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.SumberMutasi;
import com.josjis.mkb.domain.enums.TipeMutasi;
import com.josjis.mkb.domain.kontrak.Diaudit;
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

/** Mutasi stok (masuk/keluar/koreksi). Tidak pernah diubah setelah dibuat. Implements Diaudit. */
@Entity
@Table(name = "log_stok")
@AttributeOverride(name = "id", column = @Column(name = "id_log"))
public class LogStok extends BaseEntity implements Diaudit {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_item", nullable = false)
    private ItemGudang item;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pencatat", nullable = false)
    private Staff pencatat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pengambil")
    private Staff pengambil;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_permintaan")
    private Permintaan permintaan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipeMutasi tipe;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private SumberMutasi sumber;

    /** Selalu positif, kecuali KOREKSI yang menyimpan selisih bertanda (+/-). */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal jumlah;

    @Column(nullable = false)
    private Instant waktu;

    protected LogStok() {
    }

    public LogStok(ItemGudang item, Staff pencatat, Staff pengambil, Permintaan permintaan, TipeMutasi tipe,
            SumberMutasi sumber, BigDecimal jumlah) {
        this.item = item;
        this.pencatat = pencatat;
        this.pengambil = pengambil;
        this.permintaan = permintaan;
        this.tipe = tipe;
        this.sumber = sumber;
        this.jumlah = jumlah;
        this.waktu = Instant.now();
    }

    @Override
    public AuditLog keAuditLog() {
        return new AuditLog(pencatat, "MUTASI_" + tipe + "_" + sumber + " " + jumlah + " " + item.getNamaItem(),
                "LogStok", getId());
    }

    public ItemGudang getItem() { return item; }

    public Staff getPencatat() { return pencatat; }

    public Staff getPengambil() { return pengambil; }

    public Permintaan getPermintaan() { return permintaan; }

    public TipeMutasi getTipe() { return tipe; }

    public SumberMutasi getSumber() { return sumber; }

    public BigDecimal getJumlah() { return jumlah; }

    public Instant getWaktu() { return waktu; }
}
