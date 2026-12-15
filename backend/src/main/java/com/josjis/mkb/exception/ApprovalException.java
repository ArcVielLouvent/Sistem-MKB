package com.josjis.mkb.exception;

/** Persetujuan tidak sah: penyetuju salah peran, menyetujui miliknya sendiri, atau status tidak memungkinkan. */
public class ApprovalException extends ZooException {

    private static final long serialVersionUID = 1L;

    public ApprovalException(String message) {
        super(message);
    }
}
