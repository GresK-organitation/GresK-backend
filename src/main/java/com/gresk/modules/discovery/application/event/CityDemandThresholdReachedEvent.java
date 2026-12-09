package com.gresk.modules.discovery.application.event;

import org.springframework.context.ApplicationEvent;

import java.time.Instant;
import java.util.UUID;

/** Un artista ha cruzado un umbral de votos "Bring Them" en una ciudad — lead para el pipeline B2B de promotores. */
public class CityDemandThresholdReachedEvent extends ApplicationEvent {

    private final UUID artistId;
    private final String citySlug;
    private final String cityDisplayName;
    private final String countryCode;
    private final Double latitude;
    private final Double longitude;
    private final int threshold;
    private final long activeCount;
    private final Instant reachedAt;

    public CityDemandThresholdReachedEvent(Object source, UUID artistId, String citySlug, String cityDisplayName,
                                            String countryCode, Double latitude, Double longitude, int threshold,
                                            long activeCount, Instant reachedAt) {
        super(source);
        this.artistId = artistId;
        this.citySlug = citySlug;
        this.cityDisplayName = cityDisplayName;
        this.countryCode = countryCode;
        this.latitude = latitude;
        this.longitude = longitude;
        this.threshold = threshold;
        this.activeCount = activeCount;
        this.reachedAt = reachedAt;
    }

    public UUID getArtistId() { return artistId; }
    public String getCitySlug() { return citySlug; }
    public String getCityDisplayName() { return cityDisplayName; }
    public String getCountryCode() { return countryCode; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public int getThreshold() { return threshold; }
    public long getActiveCount() { return activeCount; }
    public Instant getReachedAt() { return reachedAt; }
}
