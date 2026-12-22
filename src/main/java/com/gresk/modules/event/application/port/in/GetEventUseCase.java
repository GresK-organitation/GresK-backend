package com.gresk.modules.event.application.port.in;

import com.gresk.modules.event.application.dto.EventDetails;
import com.gresk.modules.event.application.query.GetEventQuery;

/** La ficha pública de un evento. */
public interface GetEventUseCase {

    EventDetails execute(GetEventQuery query);
}
