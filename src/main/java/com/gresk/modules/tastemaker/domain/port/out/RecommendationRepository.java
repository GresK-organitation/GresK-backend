package com.gresk.modules.tastemaker.domain.port.out;

import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.RecommendationId;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

public interface RecommendationRepository {
    Recommendation save(Recommendation recommendation);
    Optional<Recommendation> findById(RecommendationId id);

    /** Todas las recomendaciones del propio tastemaker, cualquier estado — vista de gestión del creador. */
    List<Recommendation> findByTastemakerId(TastemakerId tastemakerId, PageRequest pageRequest);

    /** Solo PUBLISHED de los tastemakers indicados, más recientes primero — feed cronológico de followed. */
    List<Recommendation> findPublishedByTastemakerIds(List<TastemakerId> tastemakerIds, PageRequest pageRequest);
}
