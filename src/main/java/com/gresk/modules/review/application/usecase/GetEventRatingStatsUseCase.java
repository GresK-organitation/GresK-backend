package com.gresk.modules.review.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.shared.domain.id.EventId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetEventRatingStatsUseCase {

    private final EventApi events;

    @Transactional(readOnly = true)
    public EventView.Ratings execute(GetEventRatingStatsQuery query) {
        return events.get(EventId.of(query.eventId()).value()).ratings();
    }
}
