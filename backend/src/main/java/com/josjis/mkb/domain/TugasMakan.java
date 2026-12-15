package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.StatusTugas;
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
import java.math.BigDecimal;
import java.time.LocalDate;

/** Tugas makan harian per hewan. Implements Terjadwal. Dibuat TERJADWAL, jadi SELESAI saat pemberian dicatat. */
@Entity
@Table(name = "tugas_makan")
@AttributeOverride(name = "id", column = @Column(name = "id_tugas"))
public class TugasMakan extends BaseEntity implements Terjadwal {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_hewan", nullable = false)
    private Hewan hewan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_template", nullable = false)
    private TemplateMakan template;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pemberi")
    private Staff pemberi;

    @Column(nullable = false)
    private LocalDate tanggal;

    @Column(name = "jumlah_rencana", nullable = false, precision = 12, scale = 2)
    private BigDecimal jumlahRencana;

    @Column(name = "jumlah_diberikan", nullable = false, precision = 12, scale = 2)
    private BigDecimal jumlahDiberikan = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal sisa = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatusTugas status = StatusTugas.TERJADWAL;

    protected TugasMakan() {
    }

    TugasMakan(Hewan hewan, TemplateMakan template, LocalDate tanggal, BigDecimal jumlahRencana) {
        this.hewan = hewan;
        this.template = template;
        this.tanggal = tanggal;
        this.jumlahRencana = jumlahRencana;
    }

    /** Mencatat pemberian pakan: jumlah diberikan dan sisa; tugas menjadi SELESAI. */
    public void catatPemberian(Staff pemberi, BigDecimal diberikan, BigDecimal sisa) throws InvalidStateException {
        if (status != StatusTugas.TERJADWAL) {
            throw new InvalidStateException("Tugas makan sudah selesai dicatat");
        }
        if (diberikan == null || diberikan.signum() < 0 || sisa == null || sisa.signum() < 0) {
            throw new IllegalArgumentException("Jumlah diberikan dan sisa tidak boleh negatif");
        }
        if (sisa.compareTo(diberikan) > 0) {
            throw new IllegalArgumentException("Sisa tidak boleh lebih besar dari jumlah diberikan");
        }
        this.pemberi = pemberi;
        this.jumlahDiberikan = diberikan;
        this.sisa = sisa;
        this.status = StatusTugas.SELESAI;
    }

    @Override
    public LocalDate getTanggal() { return tanggal; }

    public Hewan getHewan() { return hewan; }

    public TemplateMakan getTemplate() { return template; }

    public Staff getPemberi() { return pemberi; }

    public BigDecimal getJumlahRencana() { return jumlahRencana; }

    public BigDecimal getJumlahDiberikan() { return jumlahDiberikan; }

    public BigDecimal getSisa() { return sisa; }

    public StatusTugas getStatus() { return status; }
}
