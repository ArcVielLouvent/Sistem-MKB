package com.josjis.mkb.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/** Template jadwal makan per spesies; tugas makan harian dibuat dari template ini. */
@Entity
@Table(name = "template_makan")
@AttributeOverride(name = "id", column = @Column(name = "id_template"))
public class TemplateMakan extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_spesies", nullable = false)
    private Spesies spesies;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_item", nullable = false)
    private ItemGudang item;

    @Column(name = "jam_makan", nullable = false)
    private LocalTime jamMakan;

    @Column(name = "takaran_per_ekor", nullable = false, precision = 12, scale = 2)
    private BigDecimal takaranPerEkor;

    protected TemplateMakan() {
    }

    TemplateMakan(Spesies spesies, ItemGudang item, LocalTime jamMakan, BigDecimal takaranPerEkor) {
        if (item.getJenis() != com.josjis.mkb.domain.enums.JenisItem.PAKAN) {
            throw new IllegalArgumentException("Template makan hanya boleh memakai barang jenis PAKAN");
        }
        if (takaranPerEkor == null || takaranPerEkor.signum() <= 0) {
            throw new IllegalArgumentException("Takaran per ekor harus lebih dari 0");
        }
        this.spesies = spesies;
        this.item = item;
        this.jamMakan = jamMakan;
        this.takaranPerEkor = takaranPerEkor;
    }

    public void ubah(ItemGudang pakan, LocalTime jam, BigDecimal takaran) {
        if (pakan.getJenis() != com.josjis.mkb.domain.enums.JenisItem.PAKAN) {
            throw new IllegalArgumentException("Template makan hanya boleh memakai barang jenis PAKAN");
        }
        if (takaran == null || takaran.signum() <= 0) {
            throw new IllegalArgumentException("Takaran per ekor harus lebih dari 0");
        }
        this.item = pakan;
        this.jamMakan = jam;
        this.takaranPerEkor = takaran;
    }

    /** Membuat tugas makan harian untuk satu hewan. */
    public TugasMakan buatTugasHarian(Hewan hewan, LocalDate tanggal) {
        return new TugasMakan(hewan, this, tanggal, takaranPerEkor);
    }

    public Spesies getSpesies() { return spesies; }

    public ItemGudang getItem() { return item; }

    public LocalTime getJamMakan() { return jamMakan; }

    public BigDecimal getTakaranPerEkor() { return takaranPerEkor; }
}
