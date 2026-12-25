package com.gresk.modules.discovery.domain.model.profile;

import com.gresk.shared.domain.id.ArtistId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class ArtistDiscoveryProfileTest {

    private static final Instant CREATED = Instant.parse("2026-01-01T10:00:00Z");
    private static final MusicBrainzArtistInfo INFO = new MusicBrainzArtistInfo("mb-1", "ES", "Girona", 2013);
    private static final NextConcert CONCERT = new NextConcert(LocalDate.of(2026, 12, 30), "Girona");

    private final ArtistDiscoveryProfile empty = ArtistDiscoveryProfile.notCalculated(ArtistId.generate(), CREATED);

    @Test
    void sinCalcular_noTieneNadaMasQueLaFechaDeAlta() {
        assertThat(empty.sizeTier()).isEqualTo(SizeTier.NO_SPOTIFY);
        assertThat(empty.greskScore()).isZero();
        assertThat(empty.nextConcert()).isNull();
        assertThat(empty.firstDiscoveredAt()).isEqualTo(CREATED);
    }

    @Test
    void recalcular_cambiaTodoMenosMusicBrainzYLaFechaDeAlta() {
        CommunitySignals community = new CommunitySignals(5, 2, 8);
        ArtistDiscoveryProfile profile = empty.withMusicBrainz(INFO)
                .recalculate(new DiscoveryProfileSignals(10, community, 3, 2, 1, CONCERT));

        assertThat(profile.sizeTier()).isEqualTo(SizeTier.MICRO);
        assertThat(profile.community()).isEqualTo(community);
        assertThat(profile.demand()).isEqualTo(3);
        assertThat(profile.greskScore()).isPositive();
        assertThat(profile.nextConcert()).isEqualTo(CONCERT);
        assertThat(profile.musicBrainz()).isEqualTo(INFO);
        assertThat(profile.firstDiscoveredAt()).isEqualTo(CREATED);
    }

    @Test
    void cambiarElProximoConcierto_noTocaElScore() {
        ArtistDiscoveryProfile profile = empty.recalculate(new DiscoveryProfileSignals(50, new CommunitySignals(1, 1, 1), 1, 0, 0, null));
        ArtistDiscoveryProfile changed = profile.withNextConcert(CONCERT);

        assertThat(changed.nextConcert()).isEqualTo(CONCERT);
        assertThat(changed.greskScore()).isEqualTo(profile.greskScore());
        assertThat(changed.withNextConcert(null).nextConcert()).isNull();
    }
}
