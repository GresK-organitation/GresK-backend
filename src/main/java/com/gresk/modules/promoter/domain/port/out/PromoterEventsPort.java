package com.gresk.modules.promoter.domain.port.out;

import com.gresk.modules.promoter.domain.model.PromoterEvent;
import com.gresk.shared.domain.id.PromoterId;

import java.util.List;

public interface PromoterEventsPort {

    /** Todos los conciertos de la promotora, los más lejanos en el futuro primero. */
    List<PromoterEvent> findAll(PromoterId promoterId);
}
