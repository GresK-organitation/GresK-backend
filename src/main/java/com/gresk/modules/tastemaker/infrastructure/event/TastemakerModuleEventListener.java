package com.gresk.modules.tastemaker.infrastructure.event;

import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.RecommendationAttribution;
import com.gresk.modules.tastemaker.domain.model.RecommendationId;
import com.gresk.modules.tastemaker.domain.model.RecommendationStatus;
import com.gresk.modules.tastemaker.domain.model.RecommendationTargetType;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationAttributionRepository;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationRepository;
import com.gresk.modules.ticket.application.event.TicketPurchasedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Reacciona a una compra de ticket para registrar, si aplica, la
 * atribución a una recomendación de tastemaker.
 * <p>
 * Se usa {@code @Async} + try/catch (igual que ContractSignedEventListener,
 * no el {@code @EventListener} síncrono de passport) a propósito: esto es
 * un efecto secundario puramente analítico para el CRM B2B — un fallo aquí
 * (recomendación borrada, id inválido, problema puntual en la tabla) nunca
 * puede abortar ni retrasar una compra que el usuario ya pagó.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TastemakerModuleEventListener implements ApplicationListener<TicketPurchasedEvent> {

    private final RecommendationRepository recommendationRepository;
    private final RecommendationAttributionRepository attributionRepository;

    @Override
    @Async
    public void onApplicationEvent(TicketPurchasedEvent event) {
        if (event.getReferralRecommendationId() == null) {
            return;
        }
        try {
            RecommendationId recommendationId = RecommendationId.of(event.getReferralRecommendationId());
            recommendationRepository.findById(recommendationId)
                    .filter(this::isPublished)
                    .filter(recommendation -> targetsThisEvent(recommendation, event))
                    .ifPresent(recommendation -> attributionRepository.save(RecommendationAttribution.attribute(
                            recommendationId, recommendation.getTastemakerId(),
                            event.getTicketId(), event.getUserId(), event.getEventId())));
        } catch (Exception e) {
            // UNIQUE(ticket_id) hace que un reintento/evento duplicado falle aquí en vez de duplicar la atribución.
            log.warn("Failed to attribute ticket {} to recommendation {}: {}",
                    event.getTicketId(), event.getReferralRecommendationId(), e.getMessage());
        }
    }

    private boolean isPublished(Recommendation recommendation) {
        return recommendation.getStatus() == RecommendationStatus.PUBLISHED;
    }

    private boolean targetsThisEvent(Recommendation recommendation, TicketPurchasedEvent event) {
        return recommendation.getTargetType() == RecommendationTargetType.EVENT
                && recommendation.getTargetId().equals(event.getEventId());
    }
}
