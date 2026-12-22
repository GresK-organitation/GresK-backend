package com.gresk.modules.review.infrastructure.web;

import com.gresk.modules.event.api.EventView;
import org.springframework.stereotype.Component;

@Component
public class EventRatingStatsResponseMapper {

    public EventRatingStatsResponse toResponse(EventView.Ratings ratings) {
        return new EventRatingStatsResponse(ratings.count(), ratings.overall(), ratings.artist(), ratings.sound(), ratings.ambience(),
                ratings.venue(), ratings.setlist());
    }
}
