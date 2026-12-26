package com.gresk.modules.ticket.application.port.in;

import java.util.UUID;

/** Cancela las entradas de un concierto cancelado y deja las pagadas por devolver. Repetirlo no cambia nada. */
public interface CancelEventTicketsUseCase {

    void execute(UUID eventId);
}
