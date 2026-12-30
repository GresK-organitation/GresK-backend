package com.gresk.modules.event.application.port.in;

import com.gresk.modules.event.application.query.CalendarEventsQuery;
import com.gresk.modules.event.domain.model.Event;

import java.util.List;

/** Los eventos de una promotora en un rango de fechas. */
public interface GetCalendarEventsUseCase {

    List<Event> execute(CalendarEventsQuery query);
}
