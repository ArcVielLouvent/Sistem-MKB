package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.JenisItem;
import com.josjis.mkb.domain.enums.RoleStaff;
import com.josjis.mkb.domain.enums.StatusPermintaan;
import com.josjis.mkb.domain.enums.SumberMutasi;
import com.josjis.mkb.domain.enums.TipeMutasi;
import com.josjis.mkb.domain.kontrak.Diaudit;
import com.josjis.mkb.domain.kontrak.Disetujui;
import com.josjis.mkb.exception.ApprovalException;
import com.josjis.mkb.exception.InvalidItemTypeException;
import com.josjis.mkb.exception.InvalidStateException;
import com.josjis.mkb.exception.ZooException;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * ABSTRACT: permintaan stok ke gudang. Subclass PermintaanPakan (disetujui Koordinator) dan PermintaanObat
 * (disetujui Kepala Gudang). Siklus: DIAJUKAN -> DISETUJUI/DITOLAK -> DISERAHKAN -> DITERIMA -> (DIKEMBALIKAN) -> SELESAI.
 * Implements Disetujui dan Diaudit. Item permintaan adalah KOMPOSISI.
 */
@Entity
@Table(name = "permintaan_stok")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "jenis", discriminatorType = DiscriminatorType.STRING, length = 10)
@AttributeOverride(name = "id", column = @Column(name = "id_permintaan"))
public abstract class Permintaan extends BaseEntity implements Disetujui, Diaudit {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pemohon", nullable = false)
    private Staff pemohon;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_penyetuju")
    private Staff penyetuju;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_penyerah")
    private Staff penyerah;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatusPermintaan status = StatusPermintaan.DIAJUKAN;

    @Column(name = "waktu_ajuan", nullable = false)
    private Instant waktuAjuan;

    @OneToMany(mappedBy = "permintaan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPermintaan> items = new ArrayList<>();

    protected Permintaan() {
    }

    protected Permintaan(Staff pemohon) {
        this.pemohon = pemohon;
        this.waktuAjuan = Instant.now();
    }

    /** Jenis barang yang boleh diminta (ABSTRACT, di-override subclass). */
    public abstract JenisItem jenisBarang();

    /** Peran yang berwenang menyetujui (ABSTRACT, di-override subclass). */
    public abstract RoleStaff penyetuju();

    public void tambahItem(ItemGudang item, BigDecimal jumlah) throws ZooException {
        if (item.getJenis() != jenisBarang()) {
            throw new InvalidItemTypeException("Permintaan " + jenisBarang() + " tidak boleh berisi barang "
                    + item.getJenis() + " (" + item.getNamaItem() + ")");
        }
        if (jumlah == null || jumlah.signum() <= 0) {
            throw new IllegalArgumentException("Jumlah diminta harus lebih dari 0");
        }
        boolean ganda = items.stream().anyMatch(i -> i.getItem().getId().equals(item.getId()));
        if (ganda) {
            throw new IllegalArgumentException("Barang " + item.getNamaItem() + " sudah ada di permintaan ini");
        }
        item.validasiPemakaian();
        items.add(new ItemPermintaan(this, item, jumlah));
    }

    /** Mengajukan permintaan: harus berisi minimal satu barang. */
    public void ajukan() {
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Permintaan harus berisi minimal satu barang");
        }
        this.status = StatusPermintaan.DIAJUKAN;
    }

    private void periksaPutusan(Staff oleh) throws ApprovalException {
        if (status != StatusPermintaan.DIAJUKAN) {
            throw new ApprovalException("Permintaan sudah berstatus " + status);
        }
        if (!oleh.bisaSebagai(penyetuju())) {
            throw new ApprovalException("Permintaan " + jenisBarang() + " hanya boleh diputuskan oleh " + penyetuju());
        }
        if (oleh.getId().equals(pemohon.getId())) {
            throw new ApprovalException("Tidak boleh menyetujui permintaan sendiri");
        }
    }

    @Override
    public void setuju(Staff oleh) throws ZooException {
        periksaPutusan(oleh);
        this.penyetuju = oleh;
        this.status = StatusPermintaan.DISETUJUI;
    }

    @Override
    public void tolak(Staff oleh) throws ZooException {
        tolak(oleh, "tanpa alasan");
    }

    /** OVERLOADING: menolak dengan alasan (alasan dicatat di audit log oleh service). */
    public void tolak(Staff oleh, String alasan) throws ZooException {
        if (alasan == null || alasan.isBlank()) {
            throw new IllegalArgumentException("Alasan penolakan wajib diisi");
        }
        periksaPutusan(oleh);
        this.penyetuju = oleh;
        this.status = StatusPermintaan.DITOLAK;
    }

    /** Staf gudang menyerahkan barang: stok berkurang, mutasi KELUAR dicatat untuk tiap barang. */
    public List<LogStok> serahkan(Staff petugas) throws ZooException {
        if (!petugas.bisaSebagai(RoleStaff.STAF_GUDANG)) {
            throw new ApprovalException("Hanya staf gudang yang boleh menyerahkan barang");
        }
        if (status != StatusPermintaan.DISETUJUI) {
            throw new InvalidStateException("Permintaan belum disetujui atau sudah diserahkan (status " + status + ")");
        }
        List<LogStok> hasil = new ArrayList<>();
        for (ItemPermintaan ip : items) {
            ip.getItem().validasiPemakaian();
            ip.getItem().kurangiStok(ip.getJumlahDiminta());
            ip.setJumlahDiserahkan(ip.getJumlahDiminta());
            hasil.add(new LogStok(ip.getItem(), petugas, pemohon, this, TipeMutasi.KELUAR,
                    SumberMutasi.PERMINTAAN, ip.getJumlahDiminta()));
        }
        this.penyerah = petugas;
        this.status = StatusPermintaan.DISERAHKAN;
        return hasil;
    }

    /** Pemohon mengonfirmasi barang sudah diterima. */
    public void konfirmasiTerima(Staff oleh) throws ZooException {
        if (!oleh.getId().equals(pemohon.getId())) {
            throw new ApprovalException("Hanya pemohon yang boleh mengonfirmasi penerimaan");
        }
        if (status != StatusPermintaan.DISERAHKAN) {
            throw new InvalidStateException("Barang belum diserahkan (status " + status + ")");
        }
        this.status = StatusPermintaan.DITERIMA;
    }

    /** Pemohon menyatakan sisa barang yang dikembalikan (key = id barang). */
    public void kembalikan(Staff oleh, Map<Long, BigDecimal> sisaPerItem) throws ZooException {
        if (!oleh.getId().equals(pemohon.getId())) {
            throw new ApprovalException("Hanya pemohon yang boleh mengembalikan sisa barang");
        }
        if (status != StatusPermintaan.DITERIMA) {
            throw new InvalidStateException("Pengembalian hanya setelah barang diterima (status " + status + ")");
        }
        boolean ada = false;
        for (ItemPermintaan ip : items) {
            BigDecimal sisa = sisaPerItem.get(ip.getItem().getId());
            if (sisa == null || sisa.signum() == 0) {
                continue;
            }
            if (sisa.signum() < 0 || sisa.compareTo(ip.getJumlahDiserahkan()) > 0) {
                throw new InvalidStateException("Sisa " + ip.getItem().getNamaItem()
                        + " melebihi jumlah yang diserahkan (" + ip.getJumlahDiserahkan() + ")");
            }
            ip.setJumlahDikembalikan(sisa);
            ada = true;
        }
        if (!ada) {
            throw new IllegalArgumentException("Tidak ada sisa barang yang dikembalikan");
        }
        this.status = StatusPermintaan.DIKEMBALIKAN;
    }

    /** Staf gudang menerima pengembalian: stok bertambah, mutasi MASUK dicatat, permintaan SELESAI. */
    public List<LogStok> terimaKembali(Staff petugas) throws ZooException {
        if (!petugas.bisaSebagai(RoleStaff.STAF_GUDANG)) {
            throw new ApprovalException("Hanya staf gudang yang boleh menerima pengembalian");
        }
        if (status != StatusPermintaan.DIKEMBALIKAN) {
            throw new InvalidStateException("Tidak ada pengembalian yang menunggu (status " + status + ")");
        }
        List<LogStok> hasil = new ArrayList<>();
        for (ItemPermintaan ip : items) {
            if (ip.getJumlahDikembalikan().signum() > 0) {
                ip.getItem().tambahStok(ip.getJumlahDikembalikan());
                hasil.add(new LogStok(ip.getItem(), petugas, pemohon, this, TipeMutasi.MASUK,
                        SumberMutasi.PENGEMBALIAN, ip.getJumlahDikembalikan()));
            }
        }
        this.status = StatusPermintaan.SELESAI;
        return hasil;
    }

    /** Pemohon menutup permintaan tanpa sisa untuk dikembalikan. */
    public void selesai(Staff oleh) throws ZooException {
        if (!oleh.getId().equals(pemohon.getId())) {
            throw new ApprovalException("Hanya pemohon yang boleh menutup permintaan");
        }
        if (status != StatusPermintaan.DITERIMA) {
            throw new InvalidStateException("Permintaan hanya bisa ditutup setelah diterima (status " + status + ")");
        }
        this.status = StatusPermintaan.SELESAI;
    }

    @Override
    public AuditLog keAuditLog() {
        return new AuditLog(pemohon, "AJUKAN_PERMINTAAN_" + jenisBarang(), "Permintaan", getId());
    }

    public Staff getPemohon() { return pemohon; }

    public Staff getPenyetuju() { return penyetuju; }

    public Staff getPenyerah() { return penyerah; }

    public StatusPermintaan getStatus() { return status; }

    public Instant getWaktuAjuan() { return waktuAjuan; }

    public List<ItemPermintaan> getItems() { return items; }
}
