package com.gresk.modules.email.domain.exception;

/** El antivirus no respondió: sin veredicto, el adjunto no se guarda ni se envía. */
public class ScannerUnavailableException extends RuntimeException {
    public ScannerUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
