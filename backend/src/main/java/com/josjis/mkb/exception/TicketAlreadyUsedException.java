package com.josjis.mkb.exception;

/** Kode QR tiket sudah pernah dipindai / tidak valid (dipetakan ke HTTP 409 oleh GlobalExceptionHandler karena turunan ZooException). */
public class TicketAlreadyUsedException extends ZooException {

    private static final long serialVersionUID = 1L;

    public TicketAlreadyUsedException(String message) {
        super(message);
    }
}
