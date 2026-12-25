package com.gresk.modules.setlist.application.port.in;

import com.gresk.modules.setlist.domain.model.Setlist;

import java.util.Optional;
import java.util.UUID;

/** El setlist de un concierto; vacío si nadie ha propuesto nada. */
public interface GetSetlistUseCase {

    Optional<Setlist> execute(UUID eventId);
}
