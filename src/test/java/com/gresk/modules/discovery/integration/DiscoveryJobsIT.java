package com.gresk.modules.discovery.integration;

import com.gresk.modules.discovery.application.port.in.profile.EnrichArtistsWithMusicBrainzUseCase;
import com.gresk.modules.discovery.application.port.in.profile.RecalculateAllDiscoveryProfilesUseCase;
import com.gresk.modules.discovery.application.port.in.profile.RefreshUpcomingEventFlagsUseCase;
import com.gresk.support.CommunityIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static com.gresk.support.ExternalServices.HTTP;
import static org.assertj.core.api.Assertions.assertThat;

/** Los tres jobs que mantienen el perfil de descubrimiento, contra PostgreSQL. */
class DiscoveryJobsIT extends CommunityIntegrationTest {

    @Autowired private RecalculateAllDiscoveryProfilesUseCase recalculate;
    @Autowired private RefreshUpcomingEventFlagsUseCase refresh;
    @Autowired private EnrichArtistsWithMusicBrainzUseCase enrich;

    @Test
    @DisplayName("Recalcula con las reseñas publicadas y el próximo concierto, y repetirlo no duplica la fila")
    void recalcula() {
        UUID artist = artist("Recalculada");
        UUID past = event(artist, Instant.now().minus(Duration.ofDays(3)), 41.4, 2.1);
        review(user("Madrid"), past, true);
        review(user("Madrid"), past, false);
        UUID hidden = user("Madrid");
        review(hidden, past, true);
        jdbc.update("UPDATE reviews SET status = 'HIDDEN' WHERE user_id = ?", hidden);
        event(artist, Instant.now().plus(Duration.ofDays(3)), 41.4, 2.1);

        recalculate.execute();
        recalculate.execute();

        Map<String, Object> row = profileOf(artist);
        assertThat(row).containsEntry("size_tier", "NO_SPOTIFY").containsEntry("gresk_review_count", 2)
                .containsEntry("gresk_verified_attendees", 1).containsEntry("known_by_count", 2)
                .containsEntry("has_upcoming_events", true).containsEntry("next_event_city", "Girona");
    }

    @Test
    @DisplayName("El refresco diario solo toca el próximo concierto")
    void refresca() {
        UUID artist = artist("Refrescada");
        profile(artist, "SMALL", 7);
        event(artist, Instant.now().plus(Duration.ofDays(3)), 41.4, 2.1);

        refresh.execute();

        assertThat(profileOf(artist)).containsEntry("size_tier", "SMALL").containsEntry("has_upcoming_events", true)
                .containsEntry("next_event_city", "Girona");
    }

    @Test
    @DisplayName("MusicBrainz rellena país, ciudad y año de quien aún no los tiene")
    void enriquece() {
        jdbc.update("DELETE FROM artist_discovery_profile");
        UUID artist = artist("Enriquecida");
        profile(artist, "SMALL", 7);
        HTTP.stubFor(get(urlPathMatching("/musicbrainz/.*")).willReturn(okJson("""
                {"artists": [{"id": "mb-1", "name": "Enriquecida", "country": "ES", "area": {"name": "Girona"}, "life-span": {"begin": "2013-05"}}]}""")));

        enrich.execute();

        assertThat(profileOf(artist)).containsEntry("musicbrainz_id", "mb-1").containsEntry("mb_country", "ES")
                .containsEntry("mb_city", "Girona").containsEntry("mb_begin_year", 2013).containsEntry("size_tier", "SMALL");
    }

    private Map<String, Object> profileOf(UUID artist) {
        return jdbc.queryForMap("SELECT * FROM artist_discovery_profile WHERE artist_id = ?", artist);
    }
}
