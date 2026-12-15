package com.josjis.mkb.domain.kontrak;

import com.josjis.mkb.domain.Staff;
import com.josjis.mkb.exception.ZooException;

/** INTERFACE: sesuatu yang harus disetujui atau ditolak (Permintaan, Pengadaan, TukarShift). */
public interface Disetujui {
    void setuju(Staff oleh) throws ZooException;

    void tolak(Staff oleh) throws ZooException;
}
