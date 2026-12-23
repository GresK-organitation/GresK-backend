package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.domain.exception.UnsupportedCalendarProviderException;
import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import com.gresk.modules.agenda.domain.port.out.ExternalCalendarPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
class CalendarProviders {

    private final Map<CalendarProvider, ExternalCalendarPort> byProvider;

    CalendarProviders(List<ExternalCalendarPort> calendars) {
        this.byProvider = calendars.stream().collect(Collectors.toMap(ExternalCalendarPort::provider, Function.identity()));
    }

    /** @throws UnsupportedCalendarProviderException si no tiene adaptador o está sin configurar */
    ExternalCalendarPort get(CalendarProvider provider) {
        ExternalCalendarPort calendar = byProvider.get(provider);
        if (calendar == null || !calendar.isConfigured()) throw new UnsupportedCalendarProviderException(provider.name());
        return calendar;
    }
}
