package com.gresk.modules.event.infrastructure.web.dto;

import java.util.List;

public record CalendarEventsResponse(
        List<CalendarEventResponse> events,
        int totalCount
) {}
