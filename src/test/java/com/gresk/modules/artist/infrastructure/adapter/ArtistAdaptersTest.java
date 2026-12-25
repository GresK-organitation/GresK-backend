package com.gresk.modules.artist.infrastructure.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsReading;
import com.gresk.modules.artist.domain.model.metrics.ArtistTractionReading;
import com.gresk.modules.artist.infrastructure.adapter.bandsintown.BandsintownTractionAdapter;
import com.gresk.modules.artist.infrastructure.adapter.spotify.SpotifyArtistMetricsAdapter;
import com.gresk.modules.artist.infrastructure.adapter.spotify.SpotifyArtistSearchAdapter;
import com.gresk.shared.infrastructure.bandsintown.BandsintownClient;
import com.gresk.shared.infrastructure.bandsintown.BandsintownDto;
import com.gresk.shared.infrastructure.spotify.SpotifyClient;
import com.gresk.shared.infrastructure.spotify.SpotifyDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ArtistAdaptersTest {

    private final SpotifyClient spotify = mock();
    private final BandsintownClient bandsintown = mock();

    @ParameterizedTest
    @CsvSource(value = {"2026-05-07, day, 2026-05-07", "2026-05, month, 2026-05-01", "2026, year, 2026-01-01", "2026, siglo, NULL",
            "NULL, day, NULL"}, nullValues = "NULL")
    void spotify_entiendeFechasIncompletas(String date, String precision, LocalDate expected) throws Exception {
        ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
        when(spotify.artistDetail("sp")).thenReturn(mapper.readValue(
                "{\"popularity\": 41, \"followers\": {\"total\": 900}}", SpotifyDto.ArtistDetailResponse.class));
        String value = date == null ? "null" : "\"" + date + "\"";
        when(spotify.latestAlbums("sp", 1)).thenReturn(mapper.readValue("{\"total\": 7, \"items\": [{\"id\": \"a\", \"name\": \"LP\", "
                + "\"release_date\": " + value + ", \"release_date_precision\": \"" + precision + "\"}]}", SpotifyDto.AlbumSearchResponse.class));

        assertThat(new SpotifyArtistMetricsAdapter(spotify).fetchMetrics("sp")).isEqualTo(new ArtistMetricsReading(41, 900, expected, 7));
    }

    @Test
    void spotify_siFallaNoHaySugerencias() {
        when(spotify.searchArtists("mourn", 5)).thenThrow(new IllegalStateException("circuito abierto"));
        assertThat(new SpotifyArtistSearchAdapter(spotify).searchByName("mourn", 5)).isEmpty();
    }

    @Test
    void bandsintown_ignoraLoQueNoEsUnNumeroYNoFallaSiNoResponde() {
        when(bandsintown.getArtist("Mourn")).thenReturn(new BandsintownDto.ArtistResponse("1", "Mourn", null, null, "1500", "muchos"));
        when(bandsintown.getArtist("Nadie")).thenThrow(new IllegalStateException("404"));
        BandsintownTractionAdapter adapter = new BandsintownTractionAdapter(bandsintown);

        assertThat(adapter.fetchTraction("Mourn")).contains(new ArtistTractionReading(1500, null));
        assertThat(adapter.fetchTraction("Nadie")).isEmpty();
    }
}
