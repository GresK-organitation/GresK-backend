package com.gresk.modules.tastemaker.domain.port.out;

import com.gresk.modules.tastemaker.domain.model.RecommendationAttribution;

/** Qué recomendación trajo cada compra. */
public interface RecommendationAttributionRepository {

    /** No hace nada si esa entrada ya estaba atribuida. */
    void saveIfAbsent(RecommendationAttribution attribution);
}
