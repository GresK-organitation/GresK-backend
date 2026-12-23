package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.tastemaker.application.command.AttributePurchaseCommand;
import com.gresk.modules.tastemaker.application.port.in.AttributePurchaseUseCase;
import com.gresk.modules.tastemaker.domain.model.RecommendationAttribution;
import com.gresk.modules.tastemaker.domain.model.RecommendationId;
import com.gresk.modules.tastemaker.domain.model.RecommendationTargetType;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationAttributionRepository;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** La recomendación la dice la app de quien compra, así que solo cuenta si estaba publicada y es de ese concierto. */
@Service
@RequiredArgsConstructor
@Transactional
public class AttributePurchaseService implements AttributePurchaseUseCase {

    private final RecommendationRepository recommendations;
    private final RecommendationAttributionRepository attributions;

    @Override
    public void execute(AttributePurchaseCommand command) {
        recommendations.findById(RecommendationId.of(command.recommendationId()))
                .filter(recommendation -> recommendation.isPublishedFor(RecommendationTargetType.EVENT, command.eventId()))
                .ifPresent(recommendation -> attributions.saveIfAbsent(RecommendationAttribution.of(recommendation, command.ticketId(),
                        command.userId(), command.eventId())));
    }
}
