package com.josjis.mkb.exception;

/** Spesies hewan tidak cocok dengan spesies peruntukan kandang. */
public class SpeciesMismatchException extends ZooException {

    private static final long serialVersionUID = 1L;

    public SpeciesMismatchException(String message) {
        super(message);
    }
}
