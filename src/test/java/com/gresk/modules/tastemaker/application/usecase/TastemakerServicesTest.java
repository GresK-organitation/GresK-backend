package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.account.api.AccountApi;
import com.gresk.modules.artist.api.ArtistTeamApi;
import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.promoter.api.PromoterApi;
import com.gresk.modules.tastemaker.application.command.AttributePurchaseCommand;
import com.gresk.modules.tastemaker.application.command.CreateRecommendationCommand;
import com.gresk.modules.tastemaker.application.command.InviteTastemakerCommand;
import com.gresk.modules.tastemaker.domain.exception.DuplicateTastemakerException;
import com.gresk.modules.tastemaker.domain.exception.InvalidTastemakerException;
import com.gresk.modules.tastemaker.domain.exception.RecommendationNotFoundException;
import com.gresk.modules.tastemaker.domain.exception.TastemakerForbiddenException;
import com.gresk.modules.tastemaker.domain.exception.TastemakerNotFoundException;
import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.RecommendationStatus;
import com.gresk.modules.tastemaker.domain.model.RecommendationTargetType;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.model.TastemakerStatus;
import com.gresk.modules.tastemaker.domain.model.TastemakerType;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.id.UserId;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Los casos de uso de los creadores con los puertos en memoria. */
class TastemakerServicesTest {

    private static final PageQuery PAGE = PageQuery.of(0, 20);
    private static final UUID CREATOR = UUID.randomUUID();
    private static final UUID FAN = UUID.randomUUID();
    private static final UUID EVENT = UUID.randomUUID();
    private static final UUID ARTIST = UUID.randomUUID();

    private final InMemoryTastemakers store = new InMemoryTastemakers();
    private final AccountApi accounts = mock(AccountApi.class);
    private final PromoterApi promoters = mock(PromoterApi.class);
    private final EventApi events = mock(EventApi.class);
    private final ArtistTeamApi teams = mock(ArtistTeamApi.class);

    private final TastemakerAccess access = new TastemakerAccess(store, store);
    private final ManageTastemakersService manage = new ManageTastemakersService(store, access, accounts, promoters);
    private final GetTastemakerService get = new GetTastemakerService(access);
    private final GetMyTastemakerProfileService mine = new GetMyTastemakerProfileService(access);
    private final FollowTastemakerService follow = new FollowTastemakerService(store, access);
    private final UnfollowTastemakerService unfollow = new UnfollowTastemakerService(store);
    private final ListTastemakerFollowersService followers = new ListTastemakerFollowersService(store);
    private final ListFollowedTastemakersService followed = new ListFollowedTastemakersService(store);
    private final CreateRecommendationService create = new CreateRecommendationService(store, access);
    private final PublishRecommendationService publish = new PublishRecommendationService(store, access, new ConflictOfInterest(events, teams));
    private final RetractRecommendationService retract = new RetractRecommendationService(store, access);
    private final GetRecommendationService read = new GetRecommendationService(access);
    private final ListRecommendationsService list = new ListRecommendationsService(store, access);
    private final GetTastemakerFeedService feed = new GetTastemakerFeedService(store, store);
    private final AttributePurchaseService attribute = new AttributePurchaseService(store, store, store);

    @Test
    void unaCuentaSoloTieneUnPerfil() {
        UUID id = invite(TastemakerType.JOURNALIST);

        assertThatThrownBy(() -> invite(TastemakerType.LABEL)).isInstanceOf(DuplicateTastemakerException.class);
        assertThat(mine.execute(CREATOR)).isSameAs(get.execute(id));
        assertThatThrownBy(() -> mine.execute(FAN)).isInstanceOf(TastemakerNotFoundException.class);
        verify(accounts, times(2)).statusOf(CREATOR);
    }

    @Test
    void soloUnaPromotoraRegistradaPuedeEntrarComoPromotora() {
        assertThatThrownBy(() -> invite(TastemakerType.PROMOTER)).isInstanceOf(InvalidTastemakerException.class);
        when(promoters.exists(CREATOR)).thenReturn(true);
        assertThat(get.execute(invite(TastemakerType.PROMOTER)).getType()).isEqualTo(TastemakerType.PROMOTER);
    }

    @Test
    void aUnCreadorRetiradoNoSeLeSigueNiPuedeRecomendar() {
        UUID id = invite(TastemakerType.JOURNALIST);
        UUID draft = draft(RecommendationTargetType.EVENT, EVENT);
        manage.execute(id);

        assertThat(manage.execute(TastemakerStatus.VERIFIED, PAGE).total()).isZero();
        assertThat(manage.execute(TastemakerStatus.REVOKED, PAGE).total()).isEqualTo(1);
        assertThatThrownBy(() -> follow.execute(id, FAN)).isInstanceOf(TastemakerForbiddenException.class);
        assertThatThrownBy(() -> draft(RecommendationTargetType.EVENT, EVENT)).isInstanceOf(TastemakerForbiddenException.class);
        assertThatThrownBy(() -> publish.execute(draft, CREATOR)).isInstanceOf(TastemakerForbiddenException.class);
    }

    @Test
    void lasPublicadasLleganAQuienLeSigue() {
        UUID id = invite(TastemakerType.JOURNALIST);
        UUID draft = draft(RecommendationTargetType.EVENT, EVENT);
        assertThat(feed.execute(FAN, PAGE).total()).isZero();

        follow.execute(id, FAN);
        follow.execute(id, FAN);
        assertThat(followers.execute(id, PAGE).content()).containsExactly(UserId.of(FAN));
        assertThat(followed.execute(FAN, PAGE).content()).containsExactly(TastemakerId.of(id));
        assertThat(feed.execute(FAN, PAGE).total()).isZero();

        publish.execute(draft, CREATOR);
        assertThat(feed.execute(FAN, PAGE).total()).isEqualTo(1);
        assertThat(list.execute(id, PAGE).total()).isEqualTo(1);

        retract.execute(draft, CREATOR);
        assertThat(feed.execute(FAN, PAGE).total()).isZero();
        unfollow.execute(id, FAN);
        assertThat(followed.execute(FAN, PAGE).total()).isZero();
    }

    @Test
    void alRetirarAUnCreadorDesapareceLoQuePublico_salvoParaEl() {
        UUID id = invite(TastemakerType.JOURNALIST);
        UUID recommendation = published(RecommendationTargetType.EVENT, EVENT).getId().value();
        follow.execute(id, FAN);
        assertThat(feed.execute(FAN, PAGE).total()).isEqualTo(1);

        manage.execute(id);

        assertThat(feed.execute(FAN, PAGE).total()).isZero();
        assertThat(list.execute(id, PAGE).total()).isZero();
        assertThatThrownBy(() -> read.execute(recommendation, FAN)).isInstanceOf(RecommendationNotFoundException.class);
        assertThat(read.execute(recommendation, CREATOR).isPublished()).isTrue();
        attribute.execute(new AttributePurchaseCommand(recommendation, UUID.randomUUID(), FAN, EVENT));
        assertThat(store.attributions()).isEmpty();
    }

    @Test
    void losBorradoresYLasRetiradasSoloLosVeSuAutor() {
        UUID id = invite(TastemakerType.JOURNALIST);
        UUID draft = draft(RecommendationTargetType.EVENT, EVENT);

        assertThat(read.execute(draft, CREATOR).getStatus()).isEqualTo(RecommendationStatus.DRAFT);
        assertThatThrownBy(() -> read.execute(draft, FAN)).isInstanceOf(RecommendationNotFoundException.class);
        assertThatThrownBy(() -> publish.execute(draft, FAN)).isInstanceOf(RecommendationNotFoundException.class);
        assertThatThrownBy(() -> retract.execute(draft, FAN)).isInstanceOf(RecommendationNotFoundException.class);
        assertThatThrownBy(() -> read.execute(UUID.randomUUID(), FAN)).isInstanceOf(RecommendationNotFoundException.class);
        assertThat(list.execute(id, CREATOR, PAGE).total()).isEqualTo(1);
        assertThatThrownBy(() -> list.execute(id, FAN, PAGE)).isInstanceOf(TastemakerNotFoundException.class);

        publish.execute(draft, CREATOR);
        assertThat(read.execute(draft, FAN).isPublished()).isTrue();
    }

    @Test
    void soloHayConflictoDeInteresSiUnaPromotoraRecomiendaLoSuyo() {
        when(promoters.exists(CREATOR)).thenReturn(true);
        invite(TastemakerType.PROMOTER);
        EventView own = mock(EventView.class);
        when(own.promoterId()).thenReturn(CREATOR);
        when(events.find(EVENT)).thenReturn(Optional.of(own));
        when(teams.isRepresentedBy(ARTIST, CREATOR)).thenReturn(true);

        assertThat(published(RecommendationTargetType.EVENT, EVENT).isConflictOfInterest()).isTrue();
        assertThat(published(RecommendationTargetType.ARTIST, ARTIST).isConflictOfInterest()).isTrue();
        assertThat(published(RecommendationTargetType.EVENT, UUID.randomUUID()).isConflictOfInterest()).isFalse();
        assertThat(published(RecommendationTargetType.VENUE, EVENT).isConflictOfInterest()).isFalse();
        assertThat(published(RecommendationTargetType.CURATED_LIST, EVENT).isConflictOfInterest()).isFalse();
    }

    @Test
    void deUnPeriodistaNoSeCalculaElConflicto() {
        invite(TastemakerType.JOURNALIST);

        assertThat(published(RecommendationTargetType.EVENT, EVENT).isConflictOfInterest()).isFalse();
        verifyNoInteractions(events, teams);
    }

    @Test
    void unaCompraSeAtribuyeUnaVezYSoloSiLaRecomendacionEstabaPublicadaParaEseConcierto() {
        invite(TastemakerType.JOURNALIST);
        UUID draft = draft(RecommendationTargetType.EVENT, EVENT);
        AttributePurchaseCommand purchase = new AttributePurchaseCommand(draft, UUID.randomUUID(), FAN, EVENT);
        attribute.execute(purchase);
        attribute.execute(new AttributePurchaseCommand(UUID.randomUUID(), UUID.randomUUID(), FAN, EVENT));
        assertThat(store.attributions()).isEmpty();

        publish.execute(draft, CREATOR);
        attribute.execute(new AttributePurchaseCommand(draft, UUID.randomUUID(), FAN, UUID.randomUUID()));
        assertThat(store.attributions()).isEmpty();

        attribute.execute(purchase);
        attribute.execute(purchase);
        assertThat(store.attributions()).singleElement().satisfies(attribution -> {
            assertThat(attribution.ticketId()).isEqualTo(purchase.ticketId());
            assertThat(attribution.recommendationId().value()).isEqualTo(draft);
        });
    }

    private UUID invite(TastemakerType type) {
        return manage.execute(new InviteTastemakerCommand(CREATOR, type, "Radio Uno", null)).getId().value();
    }

    private UUID draft(RecommendationTargetType type, UUID target) {
        return create.execute(new CreateRecommendationCommand(CREATOR, type, target, "Id", false, null)).getId().value();
    }

    private Recommendation published(RecommendationTargetType type, UUID target) {
        return publish.execute(draft(type, target), CREATOR);
    }
}
