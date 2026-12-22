package com.gresk.modules.venue.application.port.in;

import com.gresk.modules.venue.application.command.UpdateLoadingDockSpecCommand;
import com.gresk.modules.venue.domain.model.Venue;

/** Cambia los datos de carga y descarga. */
public interface UpdateLoadingDockSpecUseCase {

    Venue execute(UpdateLoadingDockSpecCommand command);
}
