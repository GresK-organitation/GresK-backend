package com.gresk.modules.ticket.application.port.in;

import com.gresk.modules.ticket.application.dto.EventAccessStats;

import java.util.UUID;

/** Cómo va la entrada de público en un evento propio. */
public interface GetEventAccessStatsUseCase {

    EventAccessStats execute(UUID eventId, UUID promoterId);
}
