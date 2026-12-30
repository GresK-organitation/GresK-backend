package com.gresk.modules.discovery.application.usecase.profile;

import com.gresk.modules.artist.api.ArtistCatalogApi;
import com.gresk.modules.artist.api.ArtistProfileView;
import com.gresk.modules.discovery.application.usecase.InMemoryDiscovery;
import com.gresk.modules.discovery.domain.model.profile.ArtistDiscoveryProfile;
import com.gresk.modules.discovery.domain.model.profile.CommunitySignals;
import com.gresk.modules.discovery.domain.model.profile.MusicBrainzArtistInfo;
import com.gresk.modules.discovery.domain.model.profile.SizeTier;
import com.gresk.modules.discovery.domain.port.out.MusicBrainzLookupPort;
import com.gresk.modules.event.api.EventCatalogApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.shared.domain.id.ArtistId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DiscoveryProfileJobsTest {

    private final ArtistCatalogApi artists = mock(ArtistCatalogApi.class);
    private final EventCatalogApi events = mock(EventCatalogApi.class);
    private final MusicBrainzLookupPort musicBrainz = mock(MusicBrainzLookupPort.class);
    private final InMemoryDiscovery db = new InMemoryDiscovery();
    private final DiscoveryProfileUpdater updater = new DiscoveryProfileUpdater(artists, events, artist -> new CommunitySignals(2, 1, 3),
            db.signals, db.profiles);
    private final ArtistId broken = ArtistId.generate();
    private final ArtistId artist = ArtistId.generate();

    @BeforeEach
    void dosArtistas_yElPrimeroFalla() {
        when(artists.findAllIds()).thenReturn(List.of(broken.value(), artist.value()));
        when(artists.find(broken.value())).thenThrow(new IllegalStateException("la base de datos no responde"));
        when(artists.find(artist.value())).thenReturn(Optional.of(new ArtistProfileView(artist.value(), "Mourn", "Barcelona", Set.of(), null,
                "", 4, "sp", "", Instant.now())));
    }

    private void nextConcert(String date) {
        when(events.findNextOfArtist(artist.value())).thenReturn(Optional.of(new EventView(UUID.randomUUID(), UUID.randomUUID(), "Bolo", null,
                EventView.Status.PUBLISHED, Instant.parse(date), Set.of(), null, null, new BigDecimal("10.00"), null, 0, null, null, List.of(),
                new EventView.Ratings(0, 0, 0, 0, 0, 0, 0))));
    }

    private ArtistDiscoveryProfile profile() {
        return db.profiles.findByArtistId(artist).orElseThrow();
    }

    @Test
    void recalcular_sigueConLosDemasYUsaElDiaDeMadrid() {
        when(artists.findLatestPopularity(artist.value())).thenReturn(Optional.of(20));
        nextConcert("2026-06-01T22:30:00Z");
        new RecalculateAllDiscoveryProfilesService(artists, updater).execute();
        assertThat(profile().sizeTier()).isEqualTo(SizeTier.SMALL);
        assertThat(profile().community()).isEqualTo(new CommunitySignals(2, 1, 3));
        assertThat(profile().nextConcert().date()).isEqualTo("2026-06-02");
    }

    @Test
    void refrescar_soloTocaLosPerfilesQueExisten() {
        RefreshUpcomingEventFlagsService refresh = new RefreshUpcomingEventFlagsService(artists, updater);
        nextConcert("2026-06-01T19:00:00Z");
        refresh.execute();
        assertThat(db.profiles.findByArtistId(artist)).isEmpty();
        db.profiles.save(ArtistDiscoveryProfile.notCalculated(artist, Instant.now()));
        refresh.execute();
        assertThat(profile().nextConcert()).isNotNull();
    }

    @Test
    void enriquecer_soloPreguntaPorLosQueNoTienenDatos() {
        db.profiles.save(ArtistDiscoveryProfile.notCalculated(broken, Instant.now()));
        db.profiles.save(ArtistDiscoveryProfile.notCalculated(artist, Instant.now()));
        MusicBrainzArtistInfo info = new MusicBrainzArtistInfo("mb", "ES", null, null);
        when(musicBrainz.searchByName("Mourn")).thenReturn(Optional.of(info));
        EnrichArtistsWithMusicBrainzService enrich = new EnrichArtistsWithMusicBrainzService(artists, db.profiles, musicBrainz, updater);
        enrich.execute();
        enrich.execute();
        assertThat(profile().musicBrainz()).isEqualTo(info);
        verify(musicBrainz, times(1)).searchByName("Mourn");
    }
}
