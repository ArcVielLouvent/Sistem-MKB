package com.josjis.mkb.exception;

/** Stok gudang tidak cukup untuk mutasi keluar (dipetakan ke HTTP 409 oleh GlobalExceptionHandler karena turunan ZooException). */
public class InsufficientStockException extends ZooException {

    private static final long serialVersionUID = 1L;

    public InsufficientStockException(String message) {
        super(message);
    }
}
