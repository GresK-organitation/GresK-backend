package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.account.domain.model.AccountId;
import com.gresk.modules.tastemaker.application.command.PublishRecommendationCommand;
import com.gresk.modules.tastemaker.domain.exception.RecommendationForbiddenException;
import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.RecommendationTargetType;
import com.gresk.modules.tastemaker.domain.model.SponsorshipInfo;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.model.TastemakerType;
import com.gresk.modules.tastemaker.domain.port.out.EventOwnershipPort;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationRepository;
import com.gresk.modules.tastemaker.domain.port.out.RosterAffiliationPort;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Cubre los tres casos de conflicto de interés descritos en el análisis de
 * producto: fiable (promotor↔evento), heurística débil (promotor↔artista
 * vía roster) y no computable (venue, o cualquier tipo de tastemaker que
 * no sea PROMOTER).
 */
@ExtendWith(MockitoExtension.class)
class PublishRecommendationUseCaseTest {

    @Mock private RecommendationRepository recommendationRepository;
    @Mock private TastemakerRepository tastemakerRepository;
    @Mock private EventOwnershipPort eventOwnershipPort;
    @Mock private RosterAffiliationPort rosterAffiliationPort;

    private PublishRecommendationUseCase useCase;

    @BeforeEach
    void setUp() {
        RecommendationOwnershipGuard guard = new RecommendationOwnershipGuard(recommendationRepository, tastemakerRepository);
        useCase = new PublishRecommendationUseCase(recommendationRepository, guard, eventOwnershipPort, rosterAffiliationPort);
    }

    private void stubSaveReturnsItsArgument() {
        when(recommendationRepository.save(org.mockito.ArgumentMatchers.any()))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void promotorRecomendandoSuPropioEventoEsConflictoFiable() {
        stubSaveReturnsItsArgument();
        UUID accountId = UUID.randomUUID();
        TastemakerProfile promoter = TastemakerProfile.invite(AccountId.of(accountId), TastemakerType.PROMOTER, "Sala X", null);
        UUID eventId = UUID.randomUUID();
        Recommendation recommendation = Recommendation.draft(
                promoter.getId(), RecommendationTargetType.EVENT, eventId, null, SponsorshipInfo.ORGANIC);

        when(recommendationRepository.findById(recommendation.getId())).thenReturn(Optional.of(recommendation));
        when(tastemakerRepository.findById(promoter.getId())).thenReturn(Optional.of(promoter));
        when(eventOwnershipPort.findPromoterIdForEvent(eventId)).thenReturn(Optional.of(accountId));

        Recommendation published = useCase.execute(
                new PublishRecommendationCommand(recommendation.getId().toString(), accountId.toString()));

        assertTrue(published.isConflictOfInterest());
    }

    @Test
    void promotorRecomendandoEventoAjenoNoEsConflicto() {
        stubSaveReturnsItsArgument();
        UUID accountId = UUID.randomUUID();
        TastemakerProfile promoter = TastemakerProfile.invite(AccountId.of(accountId), TastemakerType.PROMOTER, "Sala X", null);
        UUID eventId = UUID.randomUUID();
        Recommendation recommendation = Recommendation.draft(
                promoter.getId(), RecommendationTargetType.EVENT, eventId, null, SponsorshipInfo.ORGANIC);

        when(recommendationRepository.findById(recommendation.getId())).thenReturn(Optional.of(recommendation));
        when(tastemakerRepository.findById(promoter.getId())).thenReturn(Optional.of(promoter));
        when(eventOwnershipPort.findPromoterIdForEvent(eventId)).thenReturn(Optional.of(UUID.randomUUID()));

        Recommendation published = useCase.execute(
                new PublishRecommendationCommand(recommendation.getId().toString(), accountId.toString()));

        assertFalse(published.isConflictOfInterest());
    }

    @Test
    void promotorRecomendandoArtistaEnSuRosterEsHeuristicaDebilPositiva() {
        stubSaveReturnsItsArgument();
        UUID accountId = UUID.randomUUID();
        TastemakerProfile promoter = TastemakerProfile.invite(AccountId.of(accountId), TastemakerType.PROMOTER, "Sala X", null);
        UUID artistId = UUID.randomUUID();
        Recommendation recommendation = Recommendation.draft(
                promoter.getId(), RecommendationTargetType.ARTIST, artistId, null, SponsorshipInfo.ORGANIC);

        when(recommendationRepository.findById(recommendation.getId())).thenReturn(Optional.of(recommendation));
        when(tastemakerRepository.findById(promoter.getId())).thenReturn(Optional.of(promoter));
        when(rosterAffiliationPort.isArtistRosteredToPromoter(artistId, accountId)).thenReturn(true);

        Recommendation published = useCase.execute(
                new PublishRecommendationCommand(recommendation.getId().toString(), accountId.toString()));

        assertTrue(published.isConflictOfInterest());
    }

    @Test
    void venueNuncaEsComputableAunqueElTastemakerSeaPromotor() {
        stubSaveReturnsItsArgument();
        UUID accountId = UUID.randomUUID();
        TastemakerProfile promoter = TastemakerProfile.invite(AccountId.of(accountId), TastemakerType.PROMOTER, "Sala X", null);
        Recommendation recommendation = Recommendation.draft(
                promoter.getId(), RecommendationTargetType.VENUE, UUID.randomUUID(), null, SponsorshipInfo.ORGANIC);

        when(recommendationRepository.findById(recommendation.getId())).thenReturn(Optional.of(recommendation));
        when(tastemakerRepository.findById(promoter.getId())).thenReturn(Optional.of(promoter));

        Recommendation published = useCase.execute(
                new PublishRecommendationCommand(recommendation.getId().toString(), accountId.toString()));

        assertFalse(published.isConflictOfInterest());
        verifyNoInteractions(eventOwnershipPort, rosterAffiliationPort);
    }

    @Test
    void unSelloNuncaCalculaConflictoDeInteresPorFaltaDeDatos() {
        stubSaveReturnsItsArgument();
        UUID accountId = UUID.randomUUID();
        TastemakerProfile label = TastemakerProfile.invite(AccountId.of(accountId), TastemakerType.LABEL, "Sello X", null);
        Recommendation recommendation = Recommendation.draft(
                label.getId(), RecommendationTargetType.ARTIST, UUID.randomUUID(), null, SponsorshipInfo.ORGANIC);

        when(recommendationRepository.findById(recommendation.getId())).thenReturn(Optional.of(recommendation));
        when(tastemakerRepository.findById(label.getId())).thenReturn(Optional.of(label));

        Recommendation published = useCase.execute(
                new PublishRecommendationCommand(recommendation.getId().toString(), accountId.toString()));

        assertFalse(published.isConflictOfInterest());
        verifyNoInteractions(eventOwnershipPort, rosterAffiliationPort);
    }

    @Test
    void rechazaPublicarLaRecomendacionDeOtroTastemaker() {
        UUID ownerAccountId = UUID.randomUUID();
        UUID intruderAccountId = UUID.randomUUID();
        TastemakerProfile promoter = TastemakerProfile.invite(AccountId.of(ownerAccountId), TastemakerType.PROMOTER, "Sala X", null);
        Recommendation recommendation = Recommendation.draft(
                promoter.getId(), RecommendationTargetType.EVENT, UUID.randomUUID(), null, SponsorshipInfo.ORGANIC);

        when(recommendationRepository.findById(recommendation.getId())).thenReturn(Optional.of(recommendation));
        when(tastemakerRepository.findById(promoter.getId())).thenReturn(Optional.of(promoter));

        assertThrows(RecommendationForbiddenException.class, () -> useCase.execute(
                new PublishRecommendationCommand(recommendation.getId().toString(), intruderAccountId.toString())));
    }
}
