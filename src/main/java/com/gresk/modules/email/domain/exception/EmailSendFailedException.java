package com.gresk.modules.email.domain.exception;

/** Gmail rechazó o no pudo enviar el mensaje. */
public class EmailSendFailedException extends RuntimeException {
    public EmailSendFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
