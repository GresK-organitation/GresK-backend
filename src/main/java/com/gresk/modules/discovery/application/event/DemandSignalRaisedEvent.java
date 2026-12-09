package com.gresk.modules.discovery.application.event;

import org.springframework.context.ApplicationEvent;

import java.time.Instant;
import java.util.UUID;

public class DemandSignalRaisedEvent extends ApplicationEvent {

    private final UUID artistId;
    private final UUID userId;
    private final String citySlug;
    private final String cityDisplayName;
    private final String countryCode;
    private final Double latitude;
    private final Double longitude;
    private final long activeCountInCity;
    private final long totalActiveCount;
    private final String source;
    private final Instant raisedAt;

    public DemandSignalRaisedEvent(Object source, UUID artistId, UUID userId, String citySlug,
                                    String cityDisplayName, String countryCode, Double latitude, Double longitude,
                                    long activeCountInCity, long totalActiveCount, String demandSource,
                                    Instant raisedAt) {
        super(source);
        this.artistId = artistId;
        this.userId = userId;
        this.citySlug = citySlug;
        this.cityDisplayName = cityDisplayName;
        this.countryCode = countryCode;
        this.latitude = latitude;
        this.longitude = longitude;
        this.activeCountInCity = activeCountInCity;
        this.totalActiveCount = totalActiveCount;
        this.source = demandSource;
        this.raisedAt = raisedAt;
    }

    public UUID getArtistId() { return artistId; }
    public UUID getUserId() { return userId; }
    public String getCitySlug() { return citySlug; }
    public String getCityDisplayName() { return cityDisplayName; }
    public String getCountryCode() { return countryCode; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public long getActiveCountInCity() { return activeCountInCity; }
    public long getTotalActiveCount() { return totalActiveCount; }
    public String getSource() { return source; }
    public Instant getRaisedAt() { return raisedAt; }
}
