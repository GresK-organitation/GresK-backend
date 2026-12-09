package com.gresk.modules.tastemaker.domain.port.out;

import java.util.Optional;
import java.util.UUID;

/**
 * Consulta de solo lectura hacia el módulo event — vive aquí para evitar
 * dependencias inversas. Resuelve la única señal de conflicto de interés
 * que es un dato duro en este dominio: {@code Event.promoterId} es un
 * campo obligatorio e inmutable, así que "¿este promotor organiza este
 * evento?" no es una heurística, es una comparación directa.
 */
public interface EventOwnershipPort {
    /** @return el {@code promoterId} (mismo UUID que el accountId del promotor) dueño del evento,
     *          o vacío si el evento no existe. */
    Optional<UUID> findPromoterIdForEvent(UUID eventId);
}
