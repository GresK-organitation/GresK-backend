package com.gresk.modules.discovery.application.event;

import org.springframework.context.ApplicationEvent;

import java.time.Instant;
import java.util.UUID;

public class DemandSignalWithdrawnEvent extends ApplicationEvent {

    private final UUID artistId;
    private final UUID userId;
    private final String citySlug;
    private final long activeCountInCity;
    private final Instant withdrawnAt;

    public DemandSignalWithdrawnEvent(Object source, UUID artistId, UUID userId, String citySlug,
                                       long activeCountInCity, Instant withdrawnAt) {
        super(source);
        this.artistId = artistId;
        this.userId = userId;
        this.citySlug = citySlug;
        this.activeCountInCity = activeCountInCity;
        this.withdrawnAt = withdrawnAt;
    }

    public UUID getArtistId() { return artistId; }
    public UUID getUserId() { return userId; }
    public String getCitySlug() { return citySlug; }
    public long getActiveCountInCity() { return activeCountInCity; }
    public Instant getWithdrawnAt() { return withdrawnAt; }
}
