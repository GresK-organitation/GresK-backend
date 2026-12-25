package com.gresk.modules.promoter.application.usecase;

import com.gresk.modules.promoter.application.command.RegisterPromoterCommand;
import com.gresk.modules.promoter.application.command.UpdatePromoterProfileCommand;
import com.gresk.modules.promoter.application.dto.PromoterDashboard;
import com.gresk.modules.promoter.application.query.BringThemBoardQuery;
import com.gresk.modules.promoter.domain.exception.PromoterNotActiveException;
import com.gresk.modules.promoter.domain.exception.PromoterNotFoundException;
import com.gresk.modules.promoter.domain.model.CityDemandLead;
import com.gresk.modules.promoter.domain.model.CityDemandMilestone;
import com.gresk.modules.promoter.domain.model.PromoterStats;
import com.gresk.modules.promoter.domain.model.RecentArtist;
import com.gresk.modules.promoter.domain.port.out.CityDemandPort;
import com.gresk.shared.domain.AccountStatus;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.exception.ValidationException;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.CitySlug;
import com.gresk.support.FakeImageStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.transaction.support.TransactionOperations;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

class PromoterServicesTest {

    private static final FileUpload IMAGE = new FileUpload("logo.png", "image/png", new byte[]{1});
    private static final PromoterStats STATS = new PromoterStats(BigDecimal.TEN, 1, 4.5, 2, 20, 1, 0, BigDecimal.ONE);

    private final InMemoryPromoters promoters = new InMemoryPromoters();
    private final FakeCityDemand demand = new FakeCityDemand();
    private final FakeImageStorage images = new FakeImageStorage();
    private AccountStatus status = AccountStatus.ACTIVE;

    private final ActivePromoters activePromoters = new ActivePromoters(promoters, accountId -> status);
    private final PromoterProfileAssembler assembler = new PromoterProfileAssembler(asset -> asset.isEmpty() ? "default" : asset.value());
    private final PromoterApiService api = new PromoterApiService(promoters, activePromoters);
    private final GetPromoterProfileService getProfile = new GetPromoterProfileService(activePromoters, assembler);
    private final GetPromoterDashboardService getDashboard =
            new GetPromoterDashboardService(activePromoters, assembler, id -> STATS, demand);
    private final UpdatePromoterProfileService updateProfile = new UpdatePromoterProfileService(activePromoters, promoters);
    private final UpdatePromoterLogoService updateLogo =
            new UpdatePromoterLogoService(promoters, images, TransactionOperations.withoutTransaction());
    private final GetBringThemBoardService getBoard = new GetBringThemBoardService(demand, promoters);

    @Test
    void registrarCreaElPerfilConElIdDeLaCuenta() {
        UUID account = UUID.randomUUID();
        new RegisterPromoterService(promoters).execute(registration(account, Set.of("JAZZ")));

        assertThat(api.find(account)).hasValueSatisfying(view -> {
            assertThat(view.name()).isEqualTo("Sala");
            assertThat(view.city()).isEqualTo("Girona");
            assertThat(view.logoAssetId()).isEqualTo("logo");
            assertThat(view.genres()).containsExactly(MusicGenre.JAZZ);
        });
        assertThat(promoters.get(account).getWebsite()).isEqualTo("https://example.com");
    }

    @Test
    void registrarSinGenerosValeYConUnoInventadoNo() {
        RegisterPromoterService register = new RegisterPromoterService(promoters);
        UUID account = UUID.randomUUID();
        register.execute(registration(account, null));

        assertThat(promoters.get(account).getMusicalGenres()).isEmpty();
        assertThatThrownBy(() -> register.execute(registration(UUID.randomUUID(), Set.of("RUIDO"))))
                .isInstanceOfSatisfying(ValidationException.class, e -> assertThat(e.getCode()).isEqualTo("INVALID_GENRE"));
    }

    @ParameterizedTest
    @EnumSource(value = AccountStatus.class, names = "ACTIVE", mode = EnumSource.Mode.EXCLUDE)
    void sinLaCuentaActivaNoVeNiEditaSuPerfil(AccountStatus inactive) {
        UUID id = promoters.given("Barcelona");
        status = inactive;

        assertThatThrownBy(() -> api.requireActive(id)).isInstanceOf(PromoterNotActiveException.class);
        assertThatThrownBy(() -> getProfile.execute(id)).isInstanceOf(PromoterNotActiveException.class);
        assertThatThrownBy(() -> getDashboard.execute(id)).isInstanceOf(PromoterNotActiveException.class);
        assertThatThrownBy(() -> updateProfile.execute(id, edit(null))).isInstanceOf(PromoterNotActiveException.class);
    }

    @Test
    void unaCuentaActivaSinPerfilDePromotoraNoExiste() {
        UUID unknown = UUID.randomUUID();

        assertThatCode(() -> api.requireActive(unknown)).doesNotThrowAnyException();
        assertThat(api.exists(unknown)).isFalse();
        assertThat(api.find(unknown)).isEmpty();
        assertThatThrownBy(() -> getProfile.execute(unknown)).isInstanceOf(PromoterNotFoundException.class);
        assertThatThrownBy(() -> getBoard.execute(new BringThemBoardQuery(unknown, null, 1, 20))).isInstanceOf(PromoterNotFoundException.class);
    }

    @Test
    void elPanelMiraLaDemandaDeSuCiudadEnLaUltimaSemana() {
        UUID id = promoters.given("Málaga");

        PromoterDashboard dashboard = getDashboard.execute(id);

        assertThat(dashboard.profile()).isEqualTo(getProfile.execute(id));
        assertThat(dashboard.profile().logoUrl()).isEqualTo("default");
        assertThat(dashboard.stats()).isEqualTo(STATS);
        assertThat(dashboard.leadsInMyCity()).isEqualTo(3);
        assertThat(dashboard.newVotesLast7Days()).isEqualTo(7);
        assertThat(demand.city).isEqualTo("malaga");
        assertThat(demand.since).isCloseTo(Instant.now().minus(7, ChronoUnit.DAYS), within(1, ChronoUnit.MINUTES));
    }

    @Test
    void laDemandaEsDeSuCiudadSiNoPideOtraYAcotaElNumeroDeResultados() {
        UUID id = promoters.given("Barcelona");

        getBoard.execute(new BringThemBoardQuery(id, " ", 0, 0));
        assertThat(demand).extracting("city", "minVotes", "limit").containsExactly("barcelona", 1, 20);

        getBoard.execute(new BringThemBoardQuery(id, "Vila Real", 5, 5000));
        assertThat(demand).extracting("city", "minVotes", "limit").containsExactly("vila-real", 5, 100);
    }

    @Test
    void losHitosDeVotosSonLosDelUltimoMes() {
        UUID id = promoters.given("Málaga");

        assertThat(new GetDemandMilestonesService(activePromoters, demand).execute(id)).singleElement()
                .satisfies(milestone -> assertThat(milestone.artistId()).as("pregunta por la promotora").isEqualTo(id));
        assertThat(demand.city).isEqualTo("malaga");
        assertThat(demand.since).isCloseTo(Instant.now().minus(30, ChronoUnit.DAYS), within(1, ChronoUnit.MINUTES));
    }

    @Test
    void editarSinMandarGenerosConservaLosQueTiene() {
        UUID id = promoters.given("Barcelona");

        updateProfile.execute(id, edit(null));
        assertThat(promoters.get(id).getName().value()).isEqualTo("Otra");
        assertThat(promoters.get(id).getMusicalGenres()).containsExactly(MusicGenre.ROCK);

        updateProfile.execute(id, edit(Set.of()));
        assertThat(promoters.get(id).getMusicalGenres()).isEmpty();
    }

    @Test
    void siElLogoNoSePuedeGuardarNoQuedaLaImagen() {
        UUID id = promoters.given("Barcelona");
        updateLogo.execute(id, IMAGE);
        assertThat(promoters.get(id).getLogoAssetId().value()).isEqualTo("promoters/logos/1");
        int stored = images.stored().size();

        promoters.saveFailure = new IllegalStateException("base de datos");
        assertThatThrownBy(() -> updateLogo.execute(id, IMAGE)).isSameAs(promoters.saveFailure);
        assertThat(images.stored()).hasSize(stored);

        assertThatThrownBy(() -> updateLogo.execute(UUID.randomUUID(), IMAGE)).isInstanceOf(PromoterNotFoundException.class);
        assertThat(images.uploads()).isEqualTo(2);
    }

    @Test
    void conciertosYArtistasSonLosDeLaPromotora() {
        UUID id = promoters.given("Barcelona");
        RecentArtist artist = new RecentArtist(UUID.randomUUID(), "Grupo", "img");

        assertThat(new GetRecentArtistsService((promoter, limit) -> promoter.value().equals(id) && limit == 10 ? List.of(artist) : List.of())
                .execute(id)).containsExactly(artist);
        assertThat(new GetPromoterEventsService(promoter -> {
            assertThat(promoter.value()).isEqualTo(id);
            return List.of();
        }).execute(id)).isEmpty();
    }

    // ── Apoyo ─────────────────────────────────────────────────────────────────

    private static RegisterPromoterCommand registration(UUID account, Set<String> genres) {
        return new RegisterPromoterCommand(account, "sala@example.com", "Sala", "Plaça 2", "Girona", "España", null, genres, "logo",
                "600000000", "https://example.com");
    }

    private static UpdatePromoterProfileCommand edit(Set<String> genres) {
        return new UpdatePromoterProfileCommand("Otra", "Plaça 2", "Girona", "España", "Hola", genres);
    }

    private static class FakeCityDemand implements CityDemandPort {

        private String city;
        private int minVotes;
        private int limit;
        private Instant since;

        @Override
        public List<CityDemandLead> findLeads(CitySlug city, int minVotes, int limit) {
            this.city = city.value();
            this.minVotes = minVotes;
            this.limit = limit;
            return List.of();
        }

        @Override
        public long countLeads(CitySlug city) {
            this.city = city.value();
            return 3;
        }

        @Override
        public long countNewVotes(CitySlug city, Instant since) {
            this.since = since;
            return 7;
        }

        @Override
        public List<CityDemandMilestone> findMilestones(PromoterId promoterId, CitySlug city, Instant since) {
            this.city = city.value();
            this.since = since;
            return List.of(new CityDemandMilestone(promoterId.value(), "Mourn", city.value(), "Málaga", 25, since));
        }
    }
}
