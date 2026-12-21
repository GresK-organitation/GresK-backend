package com.gresk.modules.review.infrastructure.adapter;

import com.gresk.modules.event.api.EventRatingApi;
import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.review.domain.port.out.EventRatingPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EventRatingAdapter implements EventRatingPort {

    private final EventRatingApi eventRatingApi;

    @Override
    public void addRating(EventId eventId,
                          int artist, int sound, int ambience,
                          int venue, int setlist, int overall) {
        eventRatingApi.addRating(eventId.value(), artist, sound, ambience, venue, setlist, overall);
    }

    @Override
    public void setStats(EventId eventId, int reviewCount,
                         double avgOverall, double avgArtist, double avgSound,
                         double avgAmbience, double avgVenue, double avgSetlist) {
        eventRatingApi.replaceStats(eventId.value(), reviewCount, avgOverall, avgArtist,
                avgSound, avgAmbience, avgVenue, avgSetlist);
    }
}
