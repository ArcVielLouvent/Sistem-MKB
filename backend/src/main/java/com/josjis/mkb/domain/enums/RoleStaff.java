package com.josjis.mkb.domain.enums;

/** Enam peran staf. KOORDINATOR_ZOOKEEPER mewarisi Zookeeper dan KEPALA_GUDANG mewarisi STAF_GUDANG (sesuai class diagram). */
public enum RoleStaff {
    ADMIN, KOORDINATOR_ZOOKEEPER, ZOOKEEPER, DOKTER_HEWAN, STAF_GUDANG, KEPALA_GUDANG;

    /** true bila peran ini boleh bertindak sebagai peran lain (pewarisan peran). */
    public boolean bisaSebagai(RoleStaff lain) {
        if (this == lain) {
            return true;
        }
        return (this == KOORDINATOR_ZOOKEEPER && lain == ZOOKEEPER)
                || (this == KEPALA_GUDANG && lain == STAF_GUDANG);
    }
}
