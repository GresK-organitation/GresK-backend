package com.gresk.modules.event.application.port.in;

import com.gresk.modules.event.application.command.UpdateEventCommand;
import com.gresk.modules.event.application.dto.EventDetails;

/** Cambia los datos que se indiquen de un evento, también con la venta abierta. */
public interface UpdateEventUseCase {

    EventDetails execute(UpdateEventCommand command);
}
