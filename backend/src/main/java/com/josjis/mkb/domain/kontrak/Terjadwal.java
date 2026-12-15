package com.josjis.mkb.domain.kontrak;

import java.time.LocalDate;

/** INTERFACE: sesuatu yang punya tanggal pelaksanaan (JadwalJaga, JadwalPeriksa, TugasMakan). */
public interface Terjadwal {
    LocalDate getTanggal();
}
