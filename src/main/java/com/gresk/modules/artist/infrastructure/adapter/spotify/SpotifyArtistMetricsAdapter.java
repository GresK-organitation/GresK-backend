package com.gresk.modules.artist.infrastructure.adapter.spotify;

import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsReading;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistMetricsPort;
import com.gresk.shared.infrastructure.spotify.SpotifyClient;
import com.gresk.shared.infrastructure.spotify.SpotifyDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.YearMonth;

@Component
@RequiredArgsConstructor
public class SpotifyArtistMetricsAdapter implements ArtistMetricsPort {

    private final SpotifyClient spotify;

    @Override
    public ArtistMetricsReading fetchMetrics(String spotifyArtistId) {
        SpotifyDto.ArtistDetailResponse detail = spotify.artistDetail(spotifyArtistId);
        SpotifyDto.AlbumSearchResponse  albums = spotify.latestAlbums(spotifyArtistId, 1);

        return new ArtistMetricsReading(
                detail.popularity(),
                detail.followers().total(),
                parseReleaseDate(albums),
                albums.total()
        );
    }

    private LocalDate parseReleaseDate(SpotifyDto.AlbumSearchResponse albums) {
        if (albums.items().isEmpty()) return null;
        SpotifyDto.AlbumItemDTO item = albums.items().get(0);
        if (item.releaseDate() == null || item.releaseDate().isBlank()) return null;
        return switch (item.releaseDatePrecision()) {
            case "day"   -> LocalDate.parse(item.releaseDate());
            case "month" -> YearMonth.parse(item.releaseDate()).atDay(1);
            case "year"  -> LocalDate.of(Integer.parseInt(item.releaseDate()), 1, 1);
            default      -> null;
        };
    }
}
