package com.gresk.modules.discovery.domain.model;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.model.valueobject.CitySlug;

import java.time.Instant;
import java.util.Objects;

/**
 * Registro de que un artista ha cruzado un umbral de votos "Bring Them" en
 * una ciudad concreta. Es la fuente para las alertas de demanda del
 * pipeline B2B de promotores — se guarda una vez por (artista, ciudad,
 * umbral), nunca se repite (ver {@code CityDemandThresholdRepository#exists}).
 */
public final class CityDemandThreshold {

    private final CityDemandThresholdId id;
    private final ArtistId artistId;
    private final CitySlug citySlug;
    private final int threshold;
    private final long activeCountAtCrossing;
    private final Instant reachedAt;

    private CityDemandThreshold(CityDemandThresholdId id, ArtistId artistId, CitySlug citySlug, int threshold,
                                 long activeCountAtCrossing, Instant reachedAt) {
        this.id = Objects.requireNonNull(id, "CityDemandThresholdId is required");
        this.artistId = Objects.requireNonNull(artistId, "ArtistId is required");
        this.citySlug = Objects.requireNonNull(citySlug, "CitySlug is required");
        this.threshold = threshold;
        this.activeCountAtCrossing = activeCountAtCrossing;
        this.reachedAt = Objects.requireNonNull(reachedAt, "reachedAt is required");
    }

    public static CityDemandThreshold create(ArtistId artistId, CitySlug citySlug, int threshold,
                                              long activeCountAtCrossing) {
        return new CityDemandThreshold(CityDemandThresholdId.generate(), artistId, citySlug, threshold,
                activeCountAtCrossing, Instant.now());
    }

    public static CityDemandThreshold reconstitute(CityDemandThresholdId id, ArtistId artistId, CitySlug citySlug,
                                                    int threshold, long activeCountAtCrossing, Instant reachedAt) {
        return new CityDemandThreshold(id, artistId, citySlug, threshold, activeCountAtCrossing, reachedAt);
    }

    public CityDemandThresholdId getId() { return id; }
    public ArtistId getArtistId() { return artistId; }
    public CitySlug getCitySlug() { return citySlug; }
    public int getThreshold() { return threshold; }
    public long getActiveCountAtCrossing() { return activeCountAtCrossing; }
    public Instant getReachedAt() { return reachedAt; }
}
