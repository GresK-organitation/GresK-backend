package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.Itinerary;
import com.gresk.modules.logistics.domain.model.valueobject.ItinerarySegment;

import java.util.List;
import java.util.UUID;

/** Sustituye todos los trayectos. */
public interface UpdateItinerarySegmentsUseCase {

    Itinerary execute(UUID itineraryId, UUID promoterId, List<ItinerarySegment> segments);
}
