package com.gresk.modules.tastemaker.infrastructure.event;

import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.RecommendationAttribution;
import com.gresk.modules.tastemaker.domain.model.RecommendationId;
import com.gresk.modules.tastemaker.domain.model.RecommendationStatus;
import com.gresk.modules.tastemaker.domain.model.RecommendationTargetType;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationAttributionRepository;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationRepository;
import com.gresk.modules.ticket.api.event.TicketPurchasedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Atribuye la compra de una entrada a la recomendación de tastemaker que la trajo, si la hay. Es un
 * dato analítico: si falla, la compra ya está hecha y no se toca. Repetir el evento no duplica la
 * atribución, porque {@code ticket_id} es único.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TastemakerModuleEventListener {

    private final RecommendationRepository recommendationRepository;
    private final RecommendationAttributionRepository attributionRepository;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(TicketPurchasedEvent event) {
        if (event.referralRecommendationId() == null) {
            return;
        }
        try {
            RecommendationId recommendationId = RecommendationId.of(event.referralRecommendationId());
            recommendationRepository.findById(recommendationId)
                    .filter(this::isPublished)
                    .filter(recommendation -> targetsThisEvent(recommendation, event))
                    .ifPresent(recommendation -> attributionRepository.save(RecommendationAttribution.attribute(
                            recommendationId, recommendation.getTastemakerId(),
                            event.ticketId(), event.userId(), event.eventId())));
        } catch (Exception e) {
            // UNIQUE(ticket_id) hace que un reintento/evento duplicado falle aquí en vez de duplicar la atribución.
            log.warn("Failed to attribute ticket {} to recommendation {}: {}",
                    event.ticketId(), event.referralRecommendationId(), e.getMessage());
        }
    }

    private boolean isPublished(Recommendation recommendation) {
        return recommendation.getStatus() == RecommendationStatus.PUBLISHED;
    }

    private boolean targetsThisEvent(Recommendation recommendation, TicketPurchasedEvent event) {
        return recommendation.getTargetType() == RecommendationTargetType.EVENT
                && recommendation.getTargetId().equals(event.eventId());
    }
}
