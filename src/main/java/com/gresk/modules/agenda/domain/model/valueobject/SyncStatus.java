package com.gresk.modules.agenda.domain.model.valueobject;

public enum SyncStatus {
    CONNECTED,
    /** La promotora la desconectó. */
    DISCONNECTED,
    /** La última sincronización falló; se sigue intentando. */
    ERROR,
    /** El proveedor ya no acepta el permiso: hay que volver a conectar. */
    TOKEN_EXPIRED
}
