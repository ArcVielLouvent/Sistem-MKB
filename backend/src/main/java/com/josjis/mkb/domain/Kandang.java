package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.KondisiKebersihan;
import com.josjis.mkb.domain.enums.TipeKandang;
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
import java.util.ArrayList;
import java.util.List;

/** Kandang untuk satu spesies peruntukan. Riwayat kebersihan adalah KOMPOSISI (ikut hilang bersama kandang). */
@Entity
@Table(name = "kandang")
@AttributeOverride(name = "id", column = @Column(name = "id_kandang"))
public class Kandang extends BaseEntity {

    @Column(nullable = false, unique = true, length = 30)
    private String kode;

    @Column(nullable = false, length = 50)
    private String zona;

    @Column(name = "kapasitas_maks", nullable = false)
    private int kapasitasMaks;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private TipeKandang tipe = TipeKandang.REGULER;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_kebersihan", nullable = false, length = 20)
    private KondisiKebersihan statusKebersihan = KondisiKebersihan.BERSIH;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_spesies", nullable = false)
    private Spesies spesies;

    @OneToMany(mappedBy = "kandang")
    private List<Hewan> hewan = new ArrayList<>();

    @OneToMany(mappedBy = "kandang", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<KebersihanKandang> riwayatKebersihan = new ArrayList<>();

    protected Kandang() {
    }

    public Kandang(String kode, String zona, int kapasitasMaks, TipeKandang tipe, Spesies spesies) {
        if (kapasitasMaks <= 0) {
            throw new IllegalArgumentException("Kapasitas kandang harus lebih dari 0");
        }
        this.kode = kode;
        this.zona = zona;
        this.kapasitasMaks = kapasitasMaks;
        this.tipe = tipe == null ? TipeKandang.REGULER : tipe;
        this.spesies = spesies;
    }

    public void ubah(String zona, int kapasitasMaks, TipeKandang tipe, Spesies spesies) {
        if (kapasitasMaks <= 0) {
            throw new IllegalArgumentException("Kapasitas kandang harus lebih dari 0");
        }
        this.zona = zona;
        this.kapasitasMaks = kapasitasMaks;
        this.tipe = tipe;
        this.spesies = spesies;
    }

    /** Sisa kapasitas = kapasitas maks dikurangi hewan aktif yang menghuni. */
    public int cekKapasitas() {
        return kapasitasMaks - (int) hewan.stream().filter(Hewan::isAktif).count();
    }

    /** Apakah kandang ini diperuntukkan bagi spesies tersebut. */
    public boolean cocokUntuk(Spesies s) {
        return spesies.getId().equals(s.getId());
    }

    public boolean isKarantina() {
        return tipe == TipeKandang.KARANTINA;
    }

    public KebersihanKandang catatKebersihan(Staff staff, KondisiKebersihan kondisi) {
        KebersihanKandang k = new KebersihanKandang(this, staff, kondisi);
        riwayatKebersihan.add(k);
        this.statusKebersihan = kondisi;
        return k;
    }

    void masuk(Hewan h) {
        if (!hewan.contains(h)) {
            hewan.add(h);
        }
    }

    void keluar(Hewan h) {
        hewan.remove(h);
    }

    public String getKode() { return kode; }

    public String getZona() { return zona; }

    public int getKapasitasMaks() { return kapasitasMaks; }

    public TipeKandang getTipe() { return tipe; }

    public KondisiKebersihan getStatusKebersihan() { return statusKebersihan; }

    public Spesies getSpesies() { return spesies; }

    public List<Hewan> getHewan() { return hewan; }
}
