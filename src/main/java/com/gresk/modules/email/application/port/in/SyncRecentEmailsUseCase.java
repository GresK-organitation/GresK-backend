package com.gresk.modules.email.application.port.in;

import java.util.UUID;

/** La promotora pide leer ya sus últimos mensajes, sin esperar a un aviso. */
public interface SyncRecentEmailsUseCase {

    /** @return cuántos se han leído, estuvieran guardados o no */
    int execute(UUID promoterId, int max);
}
