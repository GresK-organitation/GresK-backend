package com.gresk.modules.tastemaker.domain.port.out;

import com.gresk.modules.tastemaker.domain.model.RecommendationAttribution;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;

import java.util.List;

public interface RecommendationAttributionRepository {
    /** Lanza una excepción de persistencia (constraint UNIQUE(ticket_id)) si ya existía — el
     *  listener que la invoca la captura para no duplicar atribuciones en un reintento. */
    RecommendationAttribution save(RecommendationAttribution attribution);

    List<RecommendationAttribution> findByTastemakerId(TastemakerId tastemakerId);
}
