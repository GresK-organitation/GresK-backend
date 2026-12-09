package com.gresk.modules.tastemaker.domain.model;

import com.gresk.modules.tastemaker.domain.exception.InvalidRecommendationException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecommendationTest {

    private final TastemakerId tastemakerId = TastemakerId.generate();

    private Recommendation newDraft() {
        return Recommendation.draft(tastemakerId, RecommendationTargetType.EVENT, UUID.randomUUID(), "nota", SponsorshipInfo.ORGANIC);
    }

    @Test
    void creaUnaRecomendacionEnBorrador() {
        Recommendation recommendation = newDraft();

        assertEquals(RecommendationStatus.DRAFT, recommendation.getStatus());
        assertFalse(recommendation.isConflictOfInterest());
    }

    @Test
    void publishTransicionaAPublishedYRegistraElSnapshotDeConflicto() {
        Recommendation recommendation = newDraft();

        recommendation.publish(true);

        assertEquals(RecommendationStatus.PUBLISHED, recommendation.getStatus());
        assertTrue(recommendation.isConflictOfInterest());
    }

    @Test
    void publicarDosVecesLanzaExcepcion() {
        Recommendation recommendation = newDraft();
        recommendation.publish(false);

        assertThrows(InvalidRecommendationException.class, () -> recommendation.publish(false));
    }

    @Test
    void retractSoloFuncionaSobreUnaPublicada() {
        Recommendation recommendation = newDraft();

        assertThrows(InvalidRecommendationException.class, recommendation::retract);

        recommendation.publish(false);
        recommendation.retract();
        assertEquals(RecommendationStatus.RETRACTED, recommendation.getStatus());
    }

    @Test
    void noSePuedePublicarUnaRecomendacionRetirada() {
        Recommendation recommendation = newDraft();
        recommendation.publish(false);
        recommendation.retract();

        assertThrows(InvalidRecommendationException.class, () -> recommendation.publish(false));
    }

    @Test
    void sponsorshipPatrocinadoRequiereNombre() {
        assertThrows(InvalidRecommendationException.class, () -> new SponsorshipInfo(true, null));
        assertThrows(InvalidRecommendationException.class, () -> new SponsorshipInfo(true, " "));
    }

    @Test
    void sponsorshipOrganicoNoAdmiteNombre() {
        assertThrows(InvalidRecommendationException.class, () -> new SponsorshipInfo(false, "Marca X"));
    }
}
