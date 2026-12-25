package com.gresk.modules.artist.infrastructure.adapter.spotify;

import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsReading;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistMetricsPort;
import com.gresk.shared.infrastructure.spotify.SpotifyClient;
import com.gresk.shared.infrastructure.spotify.SpotifyDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;

@Component
@RequiredArgsConstructor
public class SpotifyArtistMetricsAdapter implements ArtistMetricsPort {

    private final SpotifyClient spotify;

    @Override
    public ArtistMetricsReading fetchMetrics(String spotifyArtistId) {
        SpotifyDto.ArtistDetailResponse detail = spotify.artistDetail(spotifyArtistId);
        SpotifyDto.AlbumSearchResponse albums = spotify.latestAlbums(spotifyArtistId, 1);
        return new ArtistMetricsReading(detail.popularity(), detail.followers().total(),
                albums.items().isEmpty() ? null : releaseDate(albums.items().getFirst()), albums.total());
    }

    /** Spotify da a veces solo el año o el mes: cuenta como su primer día. */
    private static LocalDate releaseDate(SpotifyDto.AlbumItemDTO album) {
        String date = album.releaseDate();
        if (date == null || date.isBlank()) return null;
        return switch (album.releaseDatePrecision()) {
            case "day" -> LocalDate.parse(date);
            case "month" -> YearMonth.parse(date).atDay(1);
            case "year" -> Year.parse(date).atDay(1);
            default -> null;
        };
    }
}
