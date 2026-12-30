package com.gresk.modules.venue.application.port.in;

import com.gresk.modules.venue.application.command.RegisterVenueCommand;
import com.gresk.modules.venue.domain.model.Venue;

/**
 * Da de alta una sala. Si el sitio ya está en el catálogo, devuelve la que hay en vez de duplicarla.
 *
 * <p>La que propone una promotora queda pendiente de verificar; la que da de alta el equipo de Gresk nace verificada.
 */
public interface RegisterVenueUseCase {

    Venue execute(RegisterVenueCommand command);
}
