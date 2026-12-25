package com.gresk.modules.email.domain.model.valueobject;

public enum GmailStatus {
    CONNECTED,
    /** La última sincronización falló, pero se vuelve a intentar. */
    ERROR,
    /** Google ya no acepta el permiso: hay que volver a conectar. */
    EXPIRED
}
