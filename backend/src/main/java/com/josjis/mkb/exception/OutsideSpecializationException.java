package com.josjis.mkb.exception;

/** Dokter menangani spesies di luar spesialisasinya. */
public class OutsideSpecializationException extends ZooException {

    private static final long serialVersionUID = 1L;

    public OutsideSpecializationException(String message) {
        super(message);
    }
}
