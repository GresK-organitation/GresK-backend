package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.tastemaker.application.command.AttributePurchaseCommand;
import com.gresk.modules.tastemaker.application.port.in.AttributePurchaseUseCase;
import com.gresk.modules.tastemaker.domain.model.RecommendationAttribution;
import com.gresk.modules.tastemaker.domain.model.RecommendationId;
import com.gresk.modules.tastemaker.domain.model.RecommendationTargetType;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationAttributionRepository;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationRepository;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** La recomendación la dice la app de quien compra, así que solo cuenta si estaba publicada, es de ese concierto y el creador sigue activo. */
@Service
@RequiredArgsConstructor
@Transactional
public class AttributePurchaseService implements AttributePurchaseUseCase {

    private final RecommendationRepository recommendations;
    private final RecommendationAttributionRepository attributions;
    private final TastemakerRepository tastemakers;

    @Override
    public void execute(AttributePurchaseCommand command) {
        recommendations.findById(RecommendationId.of(command.recommendationId()))
                .filter(recommendation -> recommendation.isPublishedFor(RecommendationTargetType.EVENT, command.eventId()))
                .filter(recommendation -> tastemakers.findById(recommendation.getTastemakerId()).filter(TastemakerProfile::isActive).isPresent())
                .ifPresent(recommendation -> attributions.saveIfAbsent(RecommendationAttribution.of(recommendation, command.ticketId(),
                        command.userId(), command.eventId())));
    }
}
