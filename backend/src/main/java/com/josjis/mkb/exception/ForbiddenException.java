package com.josjis.mkb.exception;

/** Unchecked; dipetakan ke HTTP 403. */
public class ForbiddenException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ForbiddenException(String message) {
        super(message);
    }
}
