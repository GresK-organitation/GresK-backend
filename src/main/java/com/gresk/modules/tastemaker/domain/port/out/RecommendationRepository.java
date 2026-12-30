package com.gresk.modules.tastemaker.domain.port.out;

import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.RecommendationId;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.Collection;
import java.util.Optional;

/** Las recomendaciones de los creadores. */
public interface RecommendationRepository {

    Recommendation save(Recommendation recommendation);

    Optional<Recommendation> findById(RecommendationId id);

    /** Todas las de un creador, en cualquier estado, la más nueva primero. */
    PageResult<Recommendation> findByTastemaker(TastemakerId tastemakerId, PageQuery page);

    /** Las publicadas de esos creadores, sin las de los retirados; la última publicada primero. */
    PageResult<Recommendation> findPublishedBy(Collection<TastemakerId> tastemakerIds, PageQuery page);
}
