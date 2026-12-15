package com.josjis.mkb.exception;

/** Jenis item gudang tidak sesuai (pakan vs obat) (dipetakan ke HTTP 409 oleh GlobalExceptionHandler karena turunan ZooException). */
public class InvalidItemTypeException extends ZooException {

    private static final long serialVersionUID = 1L;

    public InvalidItemTypeException(String message) {
        super(message);
    }
}
