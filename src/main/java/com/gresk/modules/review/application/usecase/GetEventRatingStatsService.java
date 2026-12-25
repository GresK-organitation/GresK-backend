package com.gresk.modules.review.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.review.application.port.in.GetEventRatingStatsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetEventRatingStatsService implements GetEventRatingStatsUseCase {

    private final EventApi events;

    @Override
    public EventView.Ratings execute(UUID eventId) {
        return events.get(eventId).ratings();
    }
}
