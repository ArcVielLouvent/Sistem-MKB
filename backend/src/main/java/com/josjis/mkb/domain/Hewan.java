package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.StatusKesehatan;
import com.josjis.mkb.exception.EnclosureFullException;
import com.josjis.mkb.exception.SpeciesMismatchException;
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
import java.util.ArrayList;
import java.util.List;

/** Hewan penghuni kandang. Invarian: spesies hewan = spesies peruntukan kandang, dan kandang tidak boleh penuh. */
@Entity
@Table(name = "hewan")
@AttributeOverride(name = "id", column = @Column(name = "id_hewan"))
public class Hewan extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_spesies", nullable = false)
    private Spesies spesies;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_kandang", nullable = false)
    private Kandang kandang;

    @Column(name = "nama_hewan", nullable = false, length = 100)
    private String namaHewan;

    @Column(nullable = false)
    private int umur;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_kesehatan", nullable = false, length = 15)
    private StatusKesehatan statusKesehatan = StatusKesehatan.SEHAT;

    @Column(nullable = false)
    private boolean aktif = true;

    @OneToMany(mappedBy = "hewan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<KondisiHewan> kondisiHarian = new ArrayList<>();

    @OneToMany(mappedBy = "hewan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RiwayatPindah> riwayatPindah = new ArrayList<>();

    protected Hewan() {
    }

    public Hewan(Spesies spesies, Kandang kandang, String namaHewan, int umur) throws ZooException {
        if (umur < 0) {
            throw new IllegalArgumentException("Umur tidak boleh negatif");
        }
        periksaPenempatan(spesies, kandang);
        this.spesies = spesies;
        this.kandang = kandang;
        this.namaHewan = namaHewan;
        this.umur = umur;
        kandang.masuk(this);
    }

    private static void periksaPenempatan(Spesies spesies, Kandang tujuan) throws ZooException {
        if (!tujuan.cocokUntuk(spesies)) {
            throw new SpeciesMismatchException("Spesies hewan tidak cocok dengan peruntukan kandang " + tujuan.getKode());
        }
        if (tujuan.cekKapasitas() <= 0) {
            throw new EnclosureFullException("Kandang " + tujuan.getKode() + " penuh (kapasitas "
                    + tujuan.getKapasitasMaks() + ")");
        }
    }

    public void ubahData(String namaHewan, int umur) {
        if (umur < 0) {
            throw new IllegalArgumentException("Umur tidak boleh negatif");
        }
        this.namaHewan = namaHewan;
        this.umur = umur;
    }

    /** Pindah ke kandang tujuan; mengembalikan kandang asal. Memeriksa spesies lalu kapasitas. */
    public Kandang pindahKandang(Kandang tujuan) throws ZooException {
        if (tujuan.getId() != null && tujuan.getId().equals(kandang.getId())) {
            throw new IllegalArgumentException("Hewan sudah berada di kandang tersebut");
        }
        periksaPenempatan(spesies, tujuan);
        Kandang asal = this.kandang;
        asal.keluar(this);
        this.kandang = tujuan;
        tujuan.masuk(this);
        return asal;
    }

    public void updateStatus(StatusKesehatan status) {
        this.statusKesehatan = status;
    }

    public void nonaktifkan() {
        this.aktif = false;
        kandang.keluar(this);
    }

    public KondisiHewan catatKondisi(Staff staff, java.time.LocalDate tanggal, String nafsuMakan, String perilaku) {
        KondisiHewan k = new KondisiHewan(this, staff, tanggal, nafsuMakan, perilaku);
        kondisiHarian.add(k);
        return k;
    }

    /** Status yang menandakan hewan perlu dipisah. */
    public boolean perluIsolasi() {
        return statusKesehatan == StatusKesehatan.MENULAR;
    }

    public Spesies getSpesies() { return spesies; }

    public Kandang getKandang() { return kandang; }

    public String getNamaHewan() { return namaHewan; }

    public int getUmur() { return umur; }

    public StatusKesehatan getStatusKesehatan() { return statusKesehatan; }

    public boolean isAktif() { return aktif; }
}
