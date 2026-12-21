package com.gresk.modules.event.domain.model;

import com.gresk.shared.domain.id.EventId;
import java.time.Instant;

public record CalendarEvent(
        EventId id,
        String title,
        Instant eventDate,
        EventStatus status,
        int soldPercentage,
        String genre,   // géneros ya unidos por ", " -- el evento puede tener varios
        String city,
        String venue
) {}
