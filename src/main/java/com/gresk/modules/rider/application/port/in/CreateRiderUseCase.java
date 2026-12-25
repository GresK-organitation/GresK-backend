package com.gresk.modules.rider.application.port.in;

import com.gresk.modules.rider.application.command.CreateRiderCommand;
import com.gresk.modules.rider.domain.model.Rider;

/** Crea un borrador para un artista propio, en blanco o desde una plantilla. */
public interface CreateRiderUseCase {

    Rider execute(CreateRiderCommand command);
}
