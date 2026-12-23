package com.gresk.modules.artist.infrastructure.web.dto.metrics;

import com.gresk.modules.artist.domain.model.metrics.ArtistTractionSnapshot;
import com.gresk.modules.artist.domain.model.metrics.TractionSource;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ArtistTractionResponse(
        UUID artistId, LocalDate snapshotDate, Integer bandsintownFollowers, Integer bandsintownUpcomingShows,
        @Schema(description = "Público por ciudad; vacío mientras ninguna fuente lo dé") List<CityAudienceResponse> geographicTraction,
        Instant createdAt) {

    public record CityAudienceResponse(String city, String country, Integer audienceScore, TractionSource source) {}

    public static ArtistTractionResponse of(ArtistTractionSnapshot snapshot) {
        return new ArtistTractionResponse(snapshot.artistId().value(), snapshot.snapshotDate(), snapshot.bandsintownFollowers(),
                snapshot.bandsintownUpcomingShows(), snapshot.cityAudience().stream()
                .map(city -> new CityAudienceResponse(city.city(), city.country(), city.audienceScore(), city.source())).toList(),
                snapshot.createdAt());
    }
}
