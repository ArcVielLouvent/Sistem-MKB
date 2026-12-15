package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.RoleStaff;
import com.josjis.mkb.domain.enums.StatusTukarShift;
import com.josjis.mkb.domain.kontrak.Disetujui;
import com.josjis.mkb.exception.ApprovalException;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Pengajuan tukar shift; hanya Koordinator Zookeeper yang boleh menyetujui. Implements Disetujui. */
@Entity
@Table(name = "tukar_shift")
@AttributeOverride(name = "id", column = @Column(name = "id_tukar"))
public class TukarShift extends BaseEntity implements Disetujui {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_jadwal", nullable = false)
    private JadwalJaga jadwal;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pengaju", nullable = false)
    private Staff pengaju;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_penyetuju")
    private Staff penyetuju;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatusTukarShift status = StatusTukarShift.DIAJUKAN;

    protected TukarShift() {
    }

    TukarShift(JadwalJaga jadwal, Staff pengaju) {
        this.jadwal = jadwal;
        this.pengaju = pengaju;
    }

    private void periksa(Staff oleh) throws ApprovalException {
        if (status != StatusTukarShift.DIAJUKAN) {
            throw new ApprovalException("Pengajuan tukar shift sudah " + status);
        }
        if (!oleh.bisaSebagai(RoleStaff.KOORDINATOR_ZOOKEEPER)) {
            throw new ApprovalException("Hanya Koordinator Zookeeper yang boleh memutuskan tukar shift");
        }
        if (oleh.getId().equals(pengaju.getId())) {
            throw new ApprovalException("Tidak boleh menyetujui pengajuan sendiri");
        }
    }

    @Override
    public void setuju(Staff oleh) throws ApprovalException {
        periksa(oleh);
        this.penyetuju = oleh;
        this.status = StatusTukarShift.DISETUJUI;
    }

    @Override
    public void tolak(Staff oleh) throws ApprovalException {
        periksa(oleh);
        this.penyetuju = oleh;
        this.status = StatusTukarShift.DITOLAK;
    }

    public boolean isDisetujui() {
        return status == StatusTukarShift.DISETUJUI;
    }

    public JadwalJaga getJadwal() { return jadwal; }

    public Staff getPengaju() { return pengaju; }

    public Staff getPenyetuju() { return penyetuju; }

    public StatusTukarShift getStatus() { return status; }
}
