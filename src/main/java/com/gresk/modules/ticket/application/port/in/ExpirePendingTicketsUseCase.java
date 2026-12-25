package com.gresk.modules.ticket.application.port.in;

import java.time.Instant;

/** Cancela las entradas que llevan demasiado tiempo pendientes de pago y libera su plaza. */
public interface ExpirePendingTicketsUseCase {

    /** @return cuántas ha cancelado */
    int execute(Instant now);
}
