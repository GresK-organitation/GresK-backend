package com.gresk.modules.discovery.application.usecase.profile;

import com.gresk.modules.artist.api.ArtistCatalogApi;
import com.gresk.modules.discovery.domain.model.profile.ArtistDiscoveryProfile;
import com.gresk.modules.discovery.domain.model.profile.DiscoveryProfileSignals;
import com.gresk.modules.discovery.domain.model.profile.MusicBrainzArtistInfo;
import com.gresk.modules.discovery.domain.model.profile.NextConcert;
import com.gresk.modules.discovery.domain.port.out.ArtistDiscoveryProfileRepository;
import com.gresk.modules.discovery.domain.port.out.CommunitySignalsPort;
import com.gresk.modules.discovery.domain.port.out.DemandSignalRepository;
import com.gresk.modules.event.api.EventCatalogApi;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

/** Pone al día el perfil de un artista. Cada uno va en su propia transacción: si uno falla, los demás jobs siguen. */
@Component
@RequiredArgsConstructor
@Transactional
public class DiscoveryProfileUpdater {

    private static final int MOMENTUM_WINDOW_DAYS = 28;
    private static final ZoneId ZONE = ZoneId.of("Europe/Madrid");

    private final ArtistCatalogApi artists;
    private final EventCatalogApi events;
    private final CommunitySignalsPort community;
    private final DemandSignalRepository demand;
    private final ArtistDiscoveryProfileRepository profiles;

    /** No hace nada si el artista ya no existe. */
    public void recalculate(ArtistId artistId) {
        artists.find(artistId.value()).ifPresent(artist -> {
            ArtistDiscoveryProfile profile = profiles.findByArtistId(artistId)
                    .orElseGet(() -> ArtistDiscoveryProfile.notCalculated(artistId, artist.createdAt()));
            profiles.save(profile.recalculate(signalsOf(artistId)));
        });
    }

    /** No hace nada si el artista aún no tiene perfil. */
    public void refreshNextConcert(ArtistId artistId) {
        profiles.findByArtistId(artistId).ifPresent(profile -> profiles.save(profile.withNextConcert(nextConcertOf(artistId))));
    }

    public void addMusicBrainz(ArtistId artistId, MusicBrainzArtistInfo info) {
        profiles.findByArtistId(artistId).ifPresent(profile -> profiles.save(profile.withMusicBrainz(info)));
    }

    private DiscoveryProfileSignals signalsOf(ArtistId artistId) {
        Instant now = Instant.now();
        Instant recent = now.minus(MOMENTUM_WINDOW_DAYS, ChronoUnit.DAYS);
        Instant previous = recent.minus(MOMENTUM_WINDOW_DAYS, ChronoUnit.DAYS);
        return new DiscoveryProfileSignals(artists.findLatestPopularity(artistId.value()).orElse(null), community.findSignals(artistId),
                (int) demand.countActive(artistId), demand.countActiveFirstRaisedBetween(artistId, recent, now),
                demand.countActiveFirstRaisedBetween(artistId, previous, recent), nextConcertOf(artistId));
    }

    private NextConcert nextConcertOf(ArtistId artistId) {
        return events.findNextOfArtist(artistId.value())
                .map(event -> new NextConcert(event.date().atZone(ZONE).toLocalDate(), event.city())).orElse(null);
    }
}
