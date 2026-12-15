package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.RoleStaff;
import com.josjis.mkb.domain.enums.StatusPengadaan;
import com.josjis.mkb.domain.enums.SumberMutasi;
import com.josjis.mkb.domain.enums.TipeMutasi;
import com.josjis.mkb.domain.kontrak.Diaudit;
import com.josjis.mkb.domain.kontrak.Disetujui;
import com.josjis.mkb.exception.ApprovalException;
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

/** Pengadaan barang: diajukan staf gudang, disetujui Kepala Gudang, lalu diterima (stok bertambah). */
@Entity
@Table(name = "pengadaan")
@AttributeOverride(name = "id", column = @Column(name = "id_pengadaan"))
public class Pengadaan extends BaseEntity implements Disetujui, Diaudit {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pengaju", nullable = false)
    private Staff pengaju;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_penyetuju")
    private Staff penyetuju;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_penerima")
    private Staff penerima;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatusPengadaan status = StatusPengadaan.DIAJUKAN;

    @Column(nullable = false)
    private LocalDate tanggal;

    @OneToMany(mappedBy = "pengadaan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPengadaan> items = new ArrayList<>();

    protected Pengadaan() {
    }

    public Pengadaan(Staff pengaju) {
        this.pengaju = pengaju;
        this.tanggal = LocalDate.now();
    }

    public void tambahItem(ItemGudang item, BigDecimal jumlah) {
        if (jumlah == null || jumlah.signum() <= 0) {
            throw new IllegalArgumentException("Jumlah pengadaan harus lebih dari 0");
        }
        if (items.stream().anyMatch(i -> i.getItem().getId().equals(item.getId()))) {
            throw new IllegalArgumentException("Barang " + item.getNamaItem() + " sudah ada di pengadaan ini");
        }
        items.add(new ItemPengadaan(this, item, jumlah));
    }

    private void periksaPutusan(Staff oleh) throws ApprovalException {
        if (status != StatusPengadaan.DIAJUKAN) {
            throw new ApprovalException("Pengadaan sudah berstatus " + status);
        }
        if (!oleh.bisaSebagai(RoleStaff.KEPALA_GUDANG)) {
            throw new ApprovalException("Hanya Kepala Gudang yang boleh memutuskan pengadaan");
        }
        if (oleh.getId().equals(pengaju.getId())) {
            throw new ApprovalException("Tidak boleh menyetujui pengadaan yang diajukan sendiri");
        }
    }

    @Override
    public void setuju(Staff oleh) throws ZooException {
        periksaPutusan(oleh);
        this.penyetuju = oleh;
        this.status = StatusPengadaan.DISETUJUI;
    }

    @Override
    public void tolak(Staff oleh) throws ZooException {
        periksaPutusan(oleh);
        this.penyetuju = oleh;
        this.status = StatusPengadaan.DITOLAK;
    }

    /** Mencatat penerimaan barang (key = id barang; bila kosong, dianggap diterima sesuai jumlah diajukan). */
    public List<LogStok> terima(Staff petugas, Map<Long, BigDecimal> diterima) throws ZooException {
        if (!petugas.bisaSebagai(RoleStaff.STAF_GUDANG)) {
            throw new ApprovalException("Hanya staf gudang yang boleh mencatat penerimaan");
        }
        if (status != StatusPengadaan.DISETUJUI) {
            throw new InvalidStateException("Pengadaan belum disetujui atau sudah diterima (status " + status + ")");
        }
        List<LogStok> hasil = new ArrayList<>();
        for (ItemPengadaan ip : items) {
            BigDecimal jumlah = diterima.getOrDefault(ip.getItem().getId(), ip.getJumlahDiajukan());
            if (jumlah.signum() < 0 || jumlah.compareTo(ip.getJumlahDiajukan()) > 0) {
                throw new InvalidStateException("Jumlah diterima " + ip.getItem().getNamaItem()
                        + " harus 0 sampai " + ip.getJumlahDiajukan());
            }
            ip.setJumlahDiterima(jumlah);
            if (jumlah.signum() > 0) {
                ip.getItem().tambahStok(jumlah);
                hasil.add(new LogStok(ip.getItem(), petugas, null, null, TipeMutasi.MASUK, SumberMutasi.PENGADAAN, jumlah));
            }
        }
        if (hasil.isEmpty()) {
            throw new InvalidStateException("Tidak ada barang yang diterima");
        }
        this.penerima = petugas;
        this.status = StatusPengadaan.DITERIMA;
        return hasil;
    }

    @Override
    public AuditLog keAuditLog() {
        return new AuditLog(pengaju, "AJUKAN_PENGADAAN", "Pengadaan", getId());
    }

    public Staff getPengaju() { return pengaju; }

    public Staff getPenyetuju() { return penyetuju; }

    public Staff getPenerima() { return penerima; }

    public StatusPengadaan getStatus() { return status; }

    public LocalDate getTanggal() { return tanggal; }

    public List<ItemPengadaan> getItems() { return items; }
}
