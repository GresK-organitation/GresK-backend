package com.gresk.modules.event.infrastructure.persistence;

import com.gresk.modules.event.domain.model.CalendarEvent;
import com.gresk.modules.event.domain.model.EventId;
import org.springframework.stereotype.Component;

@Component
public class CalendarEventMapper {

    public CalendarEvent toDomain(EventEntity e) {
        int soldPercentage = 0;
        if (e.getTotalCapacity() != null && e.getTotalCapacity() > 0) {
            int available = e.getAvailableCapacity() != null ? e.getAvailableCapacity() : 0;
            soldPercentage = (int) Math.round(
                    (e.getTotalCapacity() - available) / (double) e.getTotalCapacity() * 100
            );
        }
        String genres = e.getGenres().isEmpty() ? null
                : e.getGenres().stream().map(Enum::name).sorted().collect(java.util.stream.Collectors.joining(", "));

        return new CalendarEvent(
                EventId.of(e.getId().toString()),
                e.getTitle(),
                e.getEventDate(),
                e.getStatus(),
                soldPercentage,
                genres,
                e.getVenueCitySnapshot(),
                e.getVenueNameSnapshot()
        );
    }
}
