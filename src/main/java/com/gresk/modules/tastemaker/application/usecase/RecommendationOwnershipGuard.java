package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.account.domain.model.AccountId;
import com.gresk.modules.tastemaker.domain.exception.RecommendationForbiddenException;
import com.gresk.modules.tastemaker.domain.exception.RecommendationNotFoundException;
import com.gresk.modules.tastemaker.domain.exception.TastemakerNotFoundException;
import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.RecommendationId;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationRepository;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class RecommendationOwnershipGuard {

    private final RecommendationRepository recommendationRepository;
    private final TastemakerRepository tastemakerRepository;

    record Owned(Recommendation recommendation, TastemakerProfile tastemaker) {}

    /** Carga la recomendación y su tastemaker, y exige que el requester sea el dueño de ese perfil. */
    Owned requireOwned(RecommendationId id, AccountId requesterAccountId) {
        Recommendation recommendation = recommendationRepository.findById(id)
                .orElseThrow(() -> new RecommendationNotFoundException("Recommendation not found: " + id));

        TastemakerProfile tastemaker = tastemakerRepository.findById(recommendation.getTastemakerId())
                .orElseThrow(() -> new TastemakerNotFoundException(
                        "Tastemaker not found: " + recommendation.getTastemakerId()));

        if (!tastemaker.getAccountId().equals(requesterAccountId)) {
            throw new RecommendationForbiddenException("Esta recomendación no pertenece a este tastemaker");
        }
        return new Owned(recommendation, tastemaker);
    }
}
