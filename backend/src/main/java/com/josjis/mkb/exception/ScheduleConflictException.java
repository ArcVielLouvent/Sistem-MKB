package com.josjis.mkb.exception;

/** Jadwal jaga bentrok (staf yang sama pada tanggal dan shift yang sama). */
public class ScheduleConflictException extends ZooException {

    private static final long serialVersionUID = 1L;

    public ScheduleConflictException(String message) {
        super(message);
    }
}
