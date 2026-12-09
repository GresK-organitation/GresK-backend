package com.gresk.modules.email.domain.exception;

/** La promotora no tiene Gmail conectado (o su conexión no permite enviar). */
public class GmailNotConnectedException extends RuntimeException {
    public GmailNotConnectedException(String message) {
        super(message);
    }
}
