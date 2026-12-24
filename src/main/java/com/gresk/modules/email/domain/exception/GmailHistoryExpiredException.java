package com.gresk.modules.email.domain.exception;

/** Gmail ya no guarda el historial desde donde nos quedamos (lo borra en torno a una semana). Hay que leer los mensajes recientes. */
public class GmailHistoryExpiredException extends GmailUnavailableException {

    public GmailHistoryExpiredException() {
        super("el historial ha caducado");
    }
}
