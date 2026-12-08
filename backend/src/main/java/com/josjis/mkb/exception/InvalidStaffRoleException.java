package com.josjis.mkb.exception;

/** Staff tidak memiliki peran yang dibutuhkan untuk aksi ini (dipetakan ke HTTP 409 oleh GlobalExceptionHandler karena turunan ZooException). */
public class InvalidStaffRoleException extends ZooException {

    private static final long serialVersionUID = 1L;

    public InvalidStaffRoleException(String message) {
        super(message);
    }
}
