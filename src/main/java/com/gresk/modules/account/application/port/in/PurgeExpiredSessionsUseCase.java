package com.gresk.modules.account.application.port.in;

import java.time.Instant;

/** Borra los refresh tokens caducados: ya no valen, y tampoco hacen falta para detectar reutilización. */
public interface PurgeExpiredSessionsUseCase {

    /** @return cuántos se han borrado */
    int execute(Instant now);
}
