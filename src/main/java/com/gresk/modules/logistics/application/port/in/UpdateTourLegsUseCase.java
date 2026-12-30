package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.valueobject.TourLeg;

import java.util.List;
import java.util.UUID;

/** Sustituye todas las fechas de la gira. */
public interface UpdateTourLegsUseCase {

    Tour execute(UUID tourId, UUID promoterId, List<TourLeg> legs);
}
