package com.gresk.modules.event.application.port.in;

import com.gresk.modules.event.application.command.SetDiscountCommand;
import com.gresk.modules.event.application.dto.EventDetails;

/** Rebaja la entrada, ya o a unas horas del evento. Se puede hasta que empieza. */
public interface SetDiscountUseCase {

    EventDetails execute(SetDiscountCommand command);
}
