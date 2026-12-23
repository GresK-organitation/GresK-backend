package com.gresk.modules.discovery.application.usecase.demand;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.artist.api.ArtistView;
import com.gresk.modules.discovery.api.event.CityDemandThresholdReachedEvent;
import com.gresk.modules.discovery.api.event.DemandSignalRaisedEvent;
import com.gresk.modules.discovery.api.event.DemandSignalWithdrawnEvent;
import com.gresk.modules.discovery.application.command.RaiseDemandSignalCommand;
import com.gresk.modules.discovery.application.command.WithdrawDemandSignalCommand;
import com.gresk.modules.discovery.application.dto.ArtistDemandHeatmap;
import com.gresk.modules.discovery.application.dto.MyDemand;
import com.gresk.modules.discovery.application.dto.RaiseDemandSignalResult;
import com.gresk.modules.discovery.application.query.GetArtistDemandHeatmapQuery;
import com.gresk.modules.discovery.application.usecase.InMemoryDiscovery;
import com.gresk.modules.discovery.domain.exception.ArtistNotEligibleForDemandException;
import com.gresk.modules.discovery.domain.exception.ArtistNotFoundException;
import com.gresk.modules.discovery.domain.exception.DemandVoteRateLimitExceededException;
import com.gresk.modules.discovery.domain.exception.FanCityRequiredException;
import com.gresk.modules.discovery.domain.model.demand.CityDemandTally;
import com.gresk.modules.discovery.domain.model.demand.DemandSource;
import com.gresk.modules.discovery.domain.model.demand.DemandVotePolicy;
import com.gresk.modules.discovery.domain.model.demand.GeoCity;
import com.gresk.modules.discovery.domain.model.profile.ArtistDiscoveryProfile;
import com.gresk.modules.discovery.domain.model.profile.CommunitySignals;
import com.gresk.modules.discovery.domain.model.profile.DiscoveryProfileSignals;
import com.gresk.modules.discovery.domain.port.out.DemandHeatmapPort;
import com.gresk.modules.user.api.UserApi;
import com.gresk.modules.user.api.UserView;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.valueobject.CitySlug;
import com.gresk.shared.domain.valueobject.Coordinates;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DemandServicesTest {

    private static final GeoCity GIRONA = new GeoCity(UUID.randomUUID(), new CitySlug("girona"), "ES", Coordinates.of(41.98, 2.82));

    private final InMemoryDiscovery db = new InMemoryDiscovery();
    private final ArtistApi artists = mock(ArtistApi.class);
    private final UserApi users = mock(UserApi.class);
    private final DemandHeatmapPort heatmapPort = mock(DemandHeatmapPort.class);
    private final List<Object> published = new ArrayList<>();
    private final DemandVotePolicy policy = new DemandVotePolicy(List.of(2, 50), 3, 28);
    private final FanCityResolver cities = new FanCityResolver(slug -> slug.equals(GIRONA.slug()) ? Optional.of(GIRONA) : Optional.empty());
    private final RaiseDemandSignalService raise = new RaiseDemandSignalService((scope, user) -> {}, artists, db.signals, db::recordThreshold,
            db.profiles, cities, users, policy, published::add);
    private final WithdrawDemandSignalService withdraw = new WithdrawDemandSignalService((scope, user) -> {}, db.signals, published::add);
    private final GetMyDemandService myDemand = new GetMyDemandService(db.signals, heatmapPort, cities, users);
    private final GetArtistDemandHeatmapService heatmap = new GetArtistDemandHeatmapService(db.signals, heatmapPort, policy);

    private final ArtistId artist = artist();

    private ArtistId artist() {
        ArtistId id = ArtistId.generate();
        when(artists.find(id.value())).thenReturn(Optional.of(new ArtistView(id.value(), "Mourn", null)));
        return id;
    }

    private UserId fan(String city) {
        UUID id = UUID.randomUUID();
        UserView fan = new UserView(id, "Ana", city, null, Set.of(), Instant.now());
        when(users.get(id)).thenReturn(fan);
        when(users.find(id)).thenReturn(Optional.of(fan));
        return UserId.of(id);
    }

    private RaiseDemandSignalResult vote(ArtistId artistId, UserId fan) {
        return raise.execute(new RaiseDemandSignalCommand(artistId, fan, DemandSource.HEATMAP));
    }

    @Test
    void votarSituaLaCiudadYLoAnuncia_yRepetirloNoHaceNada() {
        UserId fan = fan("Girona");
        assertThat(vote(artist, fan)).isEqualTo(new RaiseDemandSignalResult(1, 1, "Girona")).isEqualTo(vote(artist, fan));
        assertThat(published).singleElement().isInstanceOfSatisfying(DemandSignalRaisedEvent.class, event -> {
            assertThat(event.countryCode()).isEqualTo("ES");
            assertThat(event.latitude()).isEqualTo(41.98);
            assertThat(event.source()).isEqualTo("HEATMAP");
        });
    }

    @Test
    void unUmbralSeAnunciaUnaSolaVez() {
        vote(artist, fan("Villarriba"));
        UserId second = fan("villarriba");
        vote(artist, second);
        withdraw.execute(new WithdrawDemandSignalCommand(artist, second));
        vote(artist, second);
        assertThat(published).filteredOn(CityDemandThresholdReachedEvent.class::isInstance).singleElement()
                .isInstanceOfSatisfying(CityDemandThresholdReachedEvent.class, event -> {
                    assertThat(event.threshold()).isEqualTo(2);
                    assertThat(event.latitude()).isNull();
                });
        assertThat(published).filteredOn(DemandSignalWithdrawnEvent.class::isInstance).hasSize(1);
    }

    @Test
    void elTopeDiarioCuentaLosRetiradosPeroNoLosRepetidos() {
        UserId fan = fan("Girona");
        ArtistId second = artist();
        vote(artist, fan);
        vote(second, fan);
        withdraw.execute(new WithdrawDemandSignalCommand(second, fan));
        vote(artist(), fan);
        vote(artist, fan);
        assertThatThrownBy(() -> vote(artist(), fan)).isInstanceOf(DemandVoteRateLimitExceededException.class);
    }

    @Test
    void noSePuedeVotarSinArtistaSinCiudadNiAUnConsolidado() {
        UserId fan = fan("Girona");
        assertThatThrownBy(() -> vote(ArtistId.generate(), fan)).isInstanceOf(ArtistNotFoundException.class);
        assertThatThrownBy(() -> vote(artist, fan("..."))).isInstanceOf(FanCityRequiredException.class);
        db.profiles.save(ArtistDiscoveryProfile.notCalculated(artist, Instant.now())
                .recalculate(new DiscoveryProfileSignals(90, new CommunitySignals(0, 0, 0), 0, 0, 0, null)));
        assertThatThrownBy(() -> vote(artist, fan)).isInstanceOf(ArtistNotEligibleForDemandException.class);
        assertThat(published).isEmpty();
    }

    @Test
    void retirarLoQueNoSeHaVotado_noHaceNada() {
        withdraw.execute(new WithdrawDemandSignalCommand(artist, fan("Girona")));
        assertThat(published).isEmpty();
    }

    @Test
    void miVotoYElPuestoDeMiCiudad() {
        UserId fan = fan("Girona");
        when(heatmapPort.countByCity(eq(artist), any(), anyInt(), anyInt())).thenReturn(List.of(tally("madrid", 9), tally("girona", 1)));
        assertThat(myDemand.execute(artist, fan)).isEqualTo(new MyDemand(false, "girona", 0L, 2));
        vote(artist, fan);
        assertThat(myDemand.execute(artist, fan)).isEqualTo(new MyDemand(true, "girona", 1L, 2));
        assertThat(myDemand.execute(artist, fan("Vic")).cityRank()).isNull();
        assertThat(myDemand.execute(artist, fan(null))).isEqualTo(new MyDemand(false, null, null, null));
    }

    @Test
    void elMapaDaLaIntensidadYElSiguienteUmbral_yElTotalNoDependeDeLasCeldas() {
        vote(artist, fan("Girona"));
        when(heatmapPort.countByCity(eq(artist), any(), eq(1), eq(100))).thenReturn(List.of(tally("madrid", 60), tally("girona", 30)));
        ArtistDemandHeatmap map = heatmap.execute(new GetArtistDemandHeatmapQuery(artist, null, 1, 5000));
        assertThat(map.windowDays()).isEqualTo(28);
        assertThat(map.totalActive()).isEqualTo(1);
        assertThat(map.cells()).extracting(ArtistDemandHeatmap.Cell::intensity).containsExactly(1.0, 0.5);
        assertThat(map.cells()).extracting(ArtistDemandHeatmap.Cell::nextThreshold).containsExactly(null, 50);
        assertThat(new GetArtistDemandSummaryService(db.signals).execute(artist).totalActive()).isEqualTo(1);
    }

    private static CityDemandTally tally(String slug, long votes) {
        return new CityDemandTally(slug, slug, null, null, null, votes, votes);
    }
}
