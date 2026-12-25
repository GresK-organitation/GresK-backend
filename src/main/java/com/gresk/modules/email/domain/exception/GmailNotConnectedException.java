package com.gresk.modules.email.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

/** La promotora no tiene Gmail conectado, o Google ya no acepta el permiso que dio. */
public class GmailNotConnectedException extends ConflictException {

    private GmailNotConnectedException(String message) {
        super("GMAIL_NOT_CONNECTED", message);
    }

    public static GmailNotConnectedException missing() {
        return new GmailNotConnectedException("Conecta tu Gmail en Emails → Ajustes para poder usarlo desde GresK.");
    }

    public static GmailNotConnectedException authorizationLost() {
        return new GmailNotConnectedException("Tu conexión con Gmail ya no tiene permiso. Vuelve a conectarla en Emails → Ajustes.");
    }
}
