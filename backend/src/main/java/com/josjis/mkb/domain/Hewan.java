package com.josjis.mkb.domain;

import com.josjis.mkb.exception.EnclosureFullException;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

/** Data satwa. Rekam medis adalah KOMPOSISI: melekat pada satu hewan dan ikut terhapus bersamanya. */
@Entity
@Table(name = "hewan")
@AttributeOverride(name = "id", column = @Column(name = "id_hewan"))
public class Hewan extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_kandang", nullable = false)
    private Kandang kandang;

    @Column(name = "nama_hewan", nullable = false, length = 100)
    private String namaHewan;

    @Column(nullable = false, length = 100)
    private String spesies;

    @Column(nullable = false)
    private int umur;

    @Column(name = "status_kesehatan", nullable = false, length = 30)
    private String statusKesehatan;

    @OneToMany(mappedBy = "hewan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RekamMedis> rekamMedis = new ArrayList<>();

    protected Hewan() {
    }

    public Hewan(Kandang kandang, String namaHewan, String spesies, int umur, String statusKesehatan)
            throws EnclosureFullException {
        if (umur < 0) {
            throw new IllegalArgumentException("Umur tidak boleh negatif");
        }
        pastikanMuat(kandang);
        this.kandang = kandang;
        this.namaHewan = namaHewan;
        this.spesies = spesies;
        this.umur = umur;
        this.statusKesehatan = statusKesehatan;
    }

    public void ubahData(String namaBaru, String spesiesBaru, int umurBaru) {
        if (umurBaru < 0) {
            throw new IllegalArgumentException("Umur tidak boleh negatif");
        }
        this.namaHewan = namaBaru;
        this.spesies = spesiesBaru;
        this.umur = umurBaru;
    }

    public void updateStatus(String statusBaru) {
        this.statusKesehatan = statusBaru;
    }

    /** Memindahkan hewan; gagal bila kandang tujuan penuh. Pindah ke kandang yang sama tidak berefek. */
    public void pindahKandang(Kandang tujuan) throws EnclosureFullException {
        if (tujuan.getId() != null && tujuan.getId().equals(kandang.getId())) {
            return;
        }
        pastikanMuat(tujuan);
        this.kandang = tujuan;
    }

    private static void pastikanMuat(Kandang k) throws EnclosureFullException {
        if (k.cekKapasitas() <= 0) {
            throw new EnclosureFullException("Kandang zona " + k.getZona() + " sudah penuh");
        }
    }

    public Kandang getKandang() { return kandang; }

    public String getNamaHewan() { return namaHewan; }

    public String getSpesies() { return spesies; }

    public int getUmur() { return umur; }

    public String getStatusKesehatan() { return statusKesehatan; }

    public List<RekamMedis> getRekamMedis() { return rekamMedis; }
}
