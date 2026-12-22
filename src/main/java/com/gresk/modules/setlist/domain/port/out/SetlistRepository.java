package com.gresk.modules.setlist.domain.port.out;

import com.gresk.modules.setlist.domain.model.Setlist;
import com.gresk.shared.domain.id.EventId;

import java.util.Optional;

/**
 * Setlists guardados, uno por concierto como mucho. Los métodos {@code …ForUpdate} bloquean el setlist hasta el final de la
 * transacción y son obligatorios para cambiarlo: al acabar un concierto vota mucha gente a la vez y ningún voto se puede perder.
 */
public interface SetlistRepository {

    Optional<Setlist> findByEvent(EventId eventId);

    Optional<Setlist> findByEventForUpdate(EventId eventId);

    /** El del concierto; si aún no hay, lo abre vacío. */
    Setlist openForUpdate(EventId eventId);

    /** Guarda los cambios de un setlist ya abierto. */
    Setlist save(Setlist setlist);
}
