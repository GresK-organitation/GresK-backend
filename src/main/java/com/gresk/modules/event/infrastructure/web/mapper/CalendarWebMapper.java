package com.gresk.modules.event.infrastructure.web.mapper;

import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.HeatmapDay;
import com.gresk.modules.event.domain.model.VenueSnapshot;
import com.gresk.modules.event.infrastructure.web.dto.CalendarEventResponse;
import com.gresk.modules.event.infrastructure.web.dto.CalendarEventsResponse;
import com.gresk.modules.event.infrastructure.web.dto.HeatmapDayResponse;
import com.gresk.modules.event.infrastructure.web.dto.HeatmapResponse;
import org.springframework.stereotype.Component;

import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class CalendarWebMapper {

    public CalendarEventsResponse toCalendarResponse(List<Event> events) {
        return new CalendarEventsResponse(events.stream().map(CalendarWebMapper::toResponse).toList(), events.size());
    }

    public HeatmapResponse toHeatmapResponse(YearMonth month, List<HeatmapDay> days) {
        return new HeatmapResponse(month.getYear(), month.getMonthValue(), days.stream()
                .map(day -> new HeatmapDayResponse(day.date(), day.eventCount(), day.avgOccupationPercentage())).toList());
    }

    private static CalendarEventResponse toResponse(Event event) {
        VenueSnapshot venue = event.getVenue();
        String genres = event.getGenres().stream().map(Enum::name).sorted().collect(Collectors.joining(", "));
        return new CalendarEventResponse(event.getId().toString(), event.getTitle(), event.getEventDate(), event.getStatus().name(),
                event.getCapacity() != null ? event.getCapacity().soldPercentage() : 0,
                genres.isEmpty() ? null : genres,
                venue != null ? venue.city() : null, venue != null ? venue.venueName() : null);
    }
}
