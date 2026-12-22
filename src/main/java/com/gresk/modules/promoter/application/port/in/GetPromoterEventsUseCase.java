package com.gresk.modules.promoter.application.port.in;

import com.gresk.modules.promoter.domain.model.PromoterEvent;

import java.util.List;
import java.util.UUID;

/** Todos los conciertos de una promotora con sus ventas. */
public interface GetPromoterEventsUseCase {

    List<PromoterEvent> execute(UUID promoterId);
}
