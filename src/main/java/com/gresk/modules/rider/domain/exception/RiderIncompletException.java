package com.gresk.modules.rider.domain.exception;

public class RiderIncompletException extends RuntimeException {
    public RiderIncompletException(String field) {
        super("Al rider le falta algo: " + field);
    }
}
