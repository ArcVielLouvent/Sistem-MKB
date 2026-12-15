package com.josjis.mkb.domain.kontrak;

import com.josjis.mkb.domain.AuditLog;

/** INTERFACE: kejadian yang wajib meninggalkan jejak audit (LogStok, TransaksiTiket, Permintaan, Pengadaan). */
public interface Diaudit {
    AuditLog keAuditLog();
}
