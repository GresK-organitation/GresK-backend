package com.gresk.modules.event.application.port.in;

import com.gresk.modules.event.application.dto.EventDetails;

import java.util.UUID;

/** Quita la rebaja, activa o preparada, y vuelve al precio original. */
public interface RemoveDiscountUseCase {

    EventDetails execute(UUID eventId, UUID promoterId);
}
