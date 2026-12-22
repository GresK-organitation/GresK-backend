package com.gresk.modules.ticket.application.port.in;

import com.gresk.modules.ticket.application.dto.EventSalesTimeline;

import java.util.UUID;

/** Las ventas de un evento propio, día a día y por precio. */
public interface GetEventSalesTimelineUseCase {

    EventSalesTimeline execute(UUID eventId, UUID promoterId);
}
