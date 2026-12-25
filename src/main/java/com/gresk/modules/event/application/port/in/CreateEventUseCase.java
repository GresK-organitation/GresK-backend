package com.gresk.modules.event.application.port.in;

import com.gresk.modules.event.application.command.CreateEventCommand;
import com.gresk.modules.event.application.dto.EventDetails;

/** Crea un evento en borrador. Si la imagen no se puede subir, se crea sin ella. */
public interface CreateEventUseCase {

    EventDetails execute(CreateEventCommand command);
}
