package com.josjis.mkb.exception;

/** Status data tidak mengizinkan operasi ini (dipetakan ke HTTP 409 oleh GlobalExceptionHandler karena turunan ZooException). */
public class InvalidStateException extends ZooException {

    private static final long serialVersionUID = 1L;

    public InvalidStateException(String message) {
        super(message);
    }
}
