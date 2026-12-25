package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.api.event.FollowRequestedEvent;
import com.gresk.modules.social.api.event.UserFollowedEvent;
import com.gresk.modules.social.application.dto.FollowOutcome;
import com.gresk.modules.social.application.dto.FollowStats;
import com.gresk.modules.social.application.dto.FoundUser;
import com.gresk.modules.social.domain.exception.CannotFollowSelfException;
import com.gresk.modules.social.domain.exception.FollowRequestNotFoundException;
import com.gresk.modules.social.domain.exception.PrivateAccountException;
import com.gresk.modules.social.domain.exception.UserNotFoundException;
import com.gresk.modules.user.api.UserView;
import com.gresk.shared.domain.PageQuery;
import com.gresk.support.FakeUsers;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Los casos de uso de social con los puertos en memoria. */
class SocialServicesTest {

    private static final PageQuery PAGE = PageQuery.of(0, 20);

    private final InMemorySocial social = new InMemorySocial();
    private final FakeUsers users = new FakeUsers();
    private final List<Object> published = new ArrayList<>();
    private final AccountVisibility visibility = new AccountVisibility(social, social);
    private final UserDirectory directory = new UserDirectory(users);
    private final RequestFollowService requestFollow =
            new RequestFollowService((scope, user) -> {}, users, social, social, social, published::add);
    private final UnfollowUserService unfollow = new UnfollowUserService(social, social);
    private final AnswerFollowRequestService answer = new AnswerFollowRequestService(social, social, published::add);
    private final ListFollowRequestsService listRequests = new ListFollowRequestsService(social, directory);
    private final ListFollowsService lists = new ListFollowsService(social, visibility, directory);
    private final GetFollowStatsService stats = new GetFollowStatsService(social, social);
    private final SearchUsersService search = new SearchUsersService(users, social, social, social);
    private final SetAccountPrivacyService privacy = new SetAccountPrivacyService(social);
    private final GetAccountPrivacyService myPrivacy = new GetAccountPrivacyService(social);
    private final SocialApiService api = new SocialApiService(social, visibility);

    private final UUID ana = users.add("Ana");
    private final UUID berta = users.add("Berta");
    private final UUID carla = users.add("Carla");

    @Test
    void seguirUnaCuentaPublicaEsInmediatoYAvisaUnaVez() {
        assertThat(requestFollow.execute(ana, berta)).isEqualTo(FollowOutcome.FOLLOWING);
        assertThat(requestFollow.execute(ana, berta)).isEqualTo(FollowOutcome.ALREADY_FOLLOWING);

        assertThat(published).containsExactly(new UserFollowedEvent(ana, berta));
        assertThat(stats.execute(ana, berta)).isEqualTo(new FollowStats(1, 0, true, false, false));
        assertThat(stats.execute(berta, ana).targetFollowsViewer()).isTrue();
    }

    @Test
    void noSePuedeSeguirAUnoMismoNiAQuienNoExiste() {
        assertThatThrownBy(() -> requestFollow.execute(ana, ana)).isInstanceOf(CannotFollowSelfException.class);
        assertThatThrownBy(() -> requestFollow.execute(ana, UUID.randomUUID())).isInstanceOf(UserNotFoundException.class);
        assertThat(published).isEmpty();
    }

    @Test
    void laCuentaEsPublicaMientrasNoSeDigaLoContrario() {
        assertThat(myPrivacy.isPrivate(berta)).isFalse();
        privacy.execute(berta, true);
        assertThat(myPrivacy.isPrivate(berta)).isTrue();
        assertThat(myPrivacy.isPrivate(ana)).isFalse();
    }

    @Test
    void unaCuentaPrivadaTieneQueAceptar() {
        privacy.execute(berta, true);

        assertThat(requestFollow.execute(ana, berta)).isEqualTo(FollowOutcome.REQUEST_PENDING);
        assertThat(requestFollow.execute(ana, berta)).isEqualTo(FollowOutcome.ALREADY_PENDING);
        assertThat(stats.execute(ana, berta).viewerHasPendingRequest()).isTrue();
        assertThat(listRequests.execute(berta, PAGE).content()).singleElement()
                .extracting(request -> request.requester().name()).isEqualTo("Ana");

        answer.accept(berta, ana);
        assertThat(published).containsExactly(new FollowRequestedEvent(ana, berta), new UserFollowedEvent(ana, berta));
        assertThat(stats.execute(ana, berta).viewerIsFollowing()).isTrue();
        assertThat(listRequests.execute(berta, PAGE).content()).isEmpty();
        assertThatThrownBy(() -> answer.accept(berta, ana)).isInstanceOf(FollowRequestNotFoundException.class);
    }

    @Test
    void trasUnRechazoSePuedeVolverAPedir() {
        privacy.execute(berta, true);
        requestFollow.execute(ana, berta);
        answer.reject(berta, ana);

        assertThat(stats.execute(ana, berta).viewerHasPendingRequest()).isFalse();
        assertThatThrownBy(() -> answer.reject(berta, ana)).isInstanceOf(FollowRequestNotFoundException.class);
        assertThatThrownBy(() -> answer.reject(berta, carla)).isInstanceOf(FollowRequestNotFoundException.class);
        assertThat(requestFollow.execute(ana, berta)).isEqualTo(FollowOutcome.REQUEST_PENDING);
    }

    @Test
    void siLaCuentaSeHacePublicaSeguirCierraLaSolicitudPendiente() {
        privacy.execute(berta, true);
        requestFollow.execute(ana, berta);
        privacy.execute(berta, false);

        assertThat(requestFollow.execute(ana, berta)).isEqualTo(FollowOutcome.FOLLOWING);
        assertThat(listRequests.execute(berta, PAGE).content()).isEmpty();
    }

    @Test
    void dejarDeSeguirTambienRetiraLaSolicitud() {
        requestFollow.execute(ana, berta);
        unfollow.execute(ana, berta);
        assertThat(stats.execute(ana, berta).followers()).isZero();

        privacy.execute(berta, true);
        requestFollow.execute(ana, berta);
        unfollow.execute(ana, berta);
        assertThat(listRequests.execute(berta, PAGE).content()).isEmpty();
    }

    @Test
    void lasListasDeUnaCuentaPrivadaSoloLasVenEllaYSusSeguidores() {
        requestFollow.execute(carla, berta);
        requestFollow.execute(berta, ana);
        privacy.execute(berta, true);

        assertThatThrownBy(() -> lists.followersOf(berta, ana, PAGE)).isInstanceOf(PrivateAccountException.class);
        assertThatThrownBy(() -> lists.followedBy(berta, ana, PAGE)).isInstanceOf(PrivateAccountException.class);
        for (UUID viewer : List.of(berta, carla)) {
            assertThat(lists.followersOf(berta, viewer, PAGE).content()).extracting(UserView::name).containsExactly("Carla");
            assertThat(lists.followedBy(berta, viewer, PAGE).content()).extracting(UserView::name).containsExactly("Ana");
        }
    }

    @Test
    void lasListasVanDeLoMasRecienteALoMasAntiguo() {
        requestFollow.execute(ana, berta);
        requestFollow.execute(ana, carla);

        assertThat(lists.followedBy(ana, ana, PAGE).content()).extracting(UserView::name).containsExactly("Carla", "Berta");
        assertThat(lists.followedBy(ana, ana, PageQuery.of(1, 1)).content()).extracting(UserView::name).containsExactly("Berta");
        assertThat(api.findFollowing(ana, 1)).containsExactly(carla);
    }

    @Test
    void laActividadDeUnaCuentaPrivadaSoloLaVenSusSeguidores() {
        requestFollow.execute(carla, berta);
        assertThat(api.canSeeActivityOf(ana, berta)).isTrue();

        privacy.execute(berta, true);
        assertThat(api.canSeeActivityOf(ana, berta)).isFalse();
        assertThat(api.canSeeActivityOf(carla, berta)).isTrue();
        assertThat(api.canSeeActivityOf(berta, berta)).isTrue();
    }

    @Test
    void elBuscadorDiceQueRelacionTengoConCadaPersonaYNoMeIncluye() {
        requestFollow.execute(ana, carla);
        privacy.execute(berta, true);
        requestFollow.execute(ana, berta);

        assertThat(search.execute(ana, "a", PAGE)).containsExactly(
                new FoundUser(users.get(berta), true, false, true), new FoundUser(users.get(carla), false, true, false));
        assertThat(search.execute(ana, "nadie", PAGE)).isEmpty();
    }
}
