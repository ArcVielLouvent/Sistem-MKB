package com.josjis.mkb.exception;

/** Kandang sudah penuh (kapasitas maksimum tercapai) (dipetakan ke HTTP 409 oleh GlobalExceptionHandler karena turunan ZooException). */
public class EnclosureFullException extends ZooException {

    private static final long serialVersionUID = 1L;

    public EnclosureFullException(String message) {
        super(message);
    }
}
