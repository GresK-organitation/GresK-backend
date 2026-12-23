package com.gresk.modules.artist.domain.model.metrics;

import com.gresk.shared.domain.id.ArtistId;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Seguidores y conciertos anunciados de un artista en Bandsintown en una fecha. Hay una medición por día como mucho y no cambia.
 *
 * @param cityAudience dónde tiene público; vacía mientras ninguna fuente lo dé, porque ni Spotify ni Bandsintown lo publican
 */
public record ArtistTractionSnapshot(UUID id, ArtistId artistId, LocalDate snapshotDate, Integer bandsintownFollowers,
                                     Integer bandsintownUpcomingShows, List<CityAudience> cityAudience, Instant createdAt) {

    public ArtistTractionSnapshot {
        cityAudience = List.copyOf(cityAudience);
    }

    public static ArtistTractionSnapshot of(ArtistId artistId, LocalDate date, ArtistTractionReading reading) {
        return new ArtistTractionSnapshot(UUID.randomUUID(), artistId, date, reading.followers(), reading.upcomingShows(), List.of(),
                Instant.now());
    }
}
