package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.StatusOpname;
import com.josjis.mkb.exception.InvalidStateException;
import com.josjis.mkb.exception.ZooException;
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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Stok opname: dihitung staf gudang, diperiksa dan dikoreksi Kepala Gudang (alasan wajib). Detail = KOMPOSISI. */
@Entity
@Table(name = "stok_opname")
@AttributeOverride(name = "id", column = @Column(name = "id_opname"))
public class StokOpname extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pelaksana", nullable = false)
    private Staff pelaksana;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pemeriksa")
    private Staff pemeriksa;

    @Column(nullable = false)
    private LocalDate tanggal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatusOpname status = StatusOpname.DIHITUNG;

    @OneToMany(mappedBy = "opname", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetailOpname> detail = new ArrayList<>();

    protected StokOpname() {
    }

    public StokOpname(Staff pelaksana) {
        this.pelaksana = pelaksana;
        this.tanggal = LocalDate.now();
    }

    /** Menambah hasil hitung fisik; stok sistem saat ini disalin sebagai pembanding. */
    public DetailOpname tambahHitungan(ItemGudang item, BigDecimal stokFisik) {
        if (stokFisik == null || stokFisik.signum() < 0) {
            throw new IllegalArgumentException("Stok fisik tidak boleh negatif");
        }
        if (detail.stream().anyMatch(d -> d.getItem().getId().equals(item.getId()))) {
            throw new IllegalArgumentException("Barang " + item.getNamaItem() + " sudah dihitung di opname ini");
        }
        DetailOpname d = new DetailOpname(this, item, item.getJumlahStok(), stokFisik);
        detail.add(d);
        return d;
    }

    /** Kepala Gudang memeriksa hasil: setiap selisih WAJIB beralasan, lalu stok dikoreksi (key = id barang). */
    public List<LogStok> periksa(KepalaGudang pemeriksa, Map<Long, String> alasanPerItem) throws ZooException {
        if (status != StatusOpname.DIHITUNG) {
            throw new InvalidStateException("Opname sudah diperiksa");
        }
        if (detail.isEmpty()) {
            throw new InvalidStateException("Opname belum berisi hitungan");
        }
        List<LogStok> hasil = new ArrayList<>();
        for (DetailOpname d : detail) {
            if (d.getItem().getJumlahStok().compareTo(d.getStokFisik()) == 0) {
                continue;
            }
            String alasan = alasanPerItem.get(d.getItem().getId());
            hasil.add(pemeriksa.koreksiStok(d.getItem(), d.getStokFisik(), alasan));
            d.setAlasanKoreksi(alasan);
        }
        this.pemeriksa = pemeriksa;
        this.status = StatusOpname.DIPERIKSA;
        return hasil;
    }

    public Staff getPelaksana() { return pelaksana; }

    public Staff getPemeriksa() { return pemeriksa; }

    public LocalDate getTanggal() { return tanggal; }

    public StatusOpname getStatus() { return status; }

    public List<DetailOpname> getDetail() { return detail; }
}
