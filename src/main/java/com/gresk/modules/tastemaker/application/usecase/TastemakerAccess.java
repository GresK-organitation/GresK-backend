package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.tastemaker.domain.exception.RecommendationForbiddenException;
import com.gresk.modules.tastemaker.domain.exception.RecommendationNotFoundException;
import com.gresk.modules.tastemaker.domain.exception.TastemakerForbiddenException;
import com.gresk.modules.tastemaker.domain.exception.TastemakerNotFoundException;
import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.RecommendationId;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationRepository;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerRepository;
import com.gresk.shared.domain.id.AccountId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Carga perfiles y recomendaciones comprobando de quién son. */
@Component
@RequiredArgsConstructor
class TastemakerAccess {

    private final TastemakerRepository tastemakers;
    private final RecommendationRepository recommendations;

    record Owned(Recommendation recommendation, TastemakerProfile tastemaker) {}

    TastemakerProfile find(UUID tastemakerId) {
        return tastemakers.findById(TastemakerId.of(tastemakerId)).orElseThrow(TastemakerNotFoundException::new);
    }

    TastemakerProfile ofAccount(UUID accountId) {
        return tastemakers.findByAccount(AccountId.of(accountId)).orElseThrow(TastemakerNotFoundException::new);
    }

    TastemakerProfile owned(UUID tastemakerId, UUID accountId) {
        TastemakerProfile tastemaker = find(tastemakerId);
        if (!tastemaker.belongsTo(AccountId.of(accountId))) throw new TastemakerForbiddenException("Este perfil no pertenece a esta cuenta");
        return tastemaker;
    }

    Owned ownedRecommendation(UUID recommendationId, UUID accountId) {
        Recommendation recommendation = findRecommendation(recommendationId);
        TastemakerProfile tastemaker = find(recommendation.getTastemakerId().value());
        if (!tastemaker.belongsTo(AccountId.of(accountId))) throw new RecommendationForbiddenException();
        return new Owned(recommendation, tastemaker);
    }

    Recommendation visible(UUID recommendationId, UUID viewerId) {
        return findRecommendation(recommendationId);
    }

    static void requireActive(TastemakerProfile tastemaker) {
        if (!tastemaker.isActive()) throw new TastemakerForbiddenException("Este creador ya no está activo.");
    }

    private Recommendation findRecommendation(UUID id) {
        return recommendations.findById(RecommendationId.of(id)).orElseThrow(RecommendationNotFoundException::new);
    }
}
