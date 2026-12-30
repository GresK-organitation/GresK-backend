package com.gresk.modules.email.application.port.in;

/** Lee lo nuevo de todos los buzones conectados, por si un aviso no llegó o una lectura falló. */
public interface SyncMailboxesUseCase {

    void execute();
}
