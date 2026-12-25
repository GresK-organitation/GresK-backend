package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.valueobject.TourDetails;
import com.gresk.modules.logistics.domain.model.valueobject.TourLeg;

import java.util.List;
import java.util.UUID;

public interface CreateTourUseCase {

    /** @throws NotFoundException si el artista no existe o es de otra promotora */
    Tour execute(UUID promoterId, UUID artistId, TourDetails details, List<TourLeg> legs);
}
