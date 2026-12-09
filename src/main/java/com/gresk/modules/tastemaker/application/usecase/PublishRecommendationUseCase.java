package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.account.domain.model.AccountId;
import com.gresk.modules.tastemaker.application.command.PublishRecommendationCommand;
import com.gresk.modules.tastemaker.application.port.in.PublishRecommendationPort;
import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.RecommendationId;
import com.gresk.modules.tastemaker.domain.model.RecommendationTargetType;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.model.TastemakerType;
import com.gresk.modules.tastemaker.domain.port.out.EventOwnershipPort;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationRepository;
import com.gresk.modules.tastemaker.domain.port.out.RosterAffiliationPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Publica una recomendación, calculando en el servidor el snapshot de
 * conflicto de interés. Este cálculo solo cubre lo que es dato duro o
 * heurística razonable en el dominio actual — no existe ownership de
 * venues ni relación de sello↔artista fichado (ver {@link #calculateConflictOfInterest}).
 * Para esos casos la única señal disponible es el {@code sponsored}
 * autodeclarado del propio tastemaker, más moderación manual.
 */
@Service
@RequiredArgsConstructor
public class PublishRecommendationUseCase implements PublishRecommendationPort {

    private final RecommendationRepository recommendationRepository;
    private final RecommendationOwnershipGuard ownershipGuard;
    private final EventOwnershipPort eventOwnershipPort;
    private final RosterAffiliationPort rosterAffiliationPort;

    @Override
    @Transactional
    public Recommendation execute(PublishRecommendationCommand command) {
        RecommendationId id = RecommendationId.of(command.recommendationId());
        AccountId requesterAccountId = AccountId.of(UUID.fromString(command.requesterAccountId()));
        RecommendationOwnershipGuard.Owned owned = ownershipGuard.requireOwned(id, requesterAccountId);

        boolean conflictOfInterest = calculateConflictOfInterest(owned.recommendation(), owned.tastemaker());
        owned.recommendation().publish(conflictOfInterest);
        return recommendationRepository.save(owned.recommendation());
    }

    private boolean calculateConflictOfInterest(Recommendation recommendation, TastemakerProfile tastemaker) {
        if (tastemaker.getType() != TastemakerType.PROMOTER) {
            // LABEL/JOURNALIST/MEDIA_OUTLET/LOCAL_ARTIST: no hay ningún dato de ownership
            // que consultar en este dominio — no computable, no se finge una heurística.
            return false;
        }

        // PromoterId es, por construcción, el mismo UUID que AccountId (ver RegisterPromoterUseCase).
        UUID promoterId = tastemaker.getAccountId().value();

        if (recommendation.getTargetType() == RecommendationTargetType.EVENT) {
            // Dato duro: Event.promoterId es un campo obligatorio e inmutable.
            return eventOwnershipPort.findPromoterIdForEvent(recommendation.getTargetId())
                    .map(promoterId::equals)
                    .orElse(false);
        }

        if (recommendation.getTargetType() == RecommendationTargetType.ARTIST) {
            // Heurística débil: RosterMember es un contacto de representación, no exclusividad.
            return rosterAffiliationPort.isArtistRosteredToPromoter(recommendation.getTargetId(), promoterId);
        }

        // VENUE: el catálogo de recintos es global y no tiene ownership en el dominio —
        // cualquier heurística aquí generaría falsos positivos sistemáticos.
        // CURATED_LIST: fuera del alcance del conflicto de interés en v1.
        return false;
    }
}
