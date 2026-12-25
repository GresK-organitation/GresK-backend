package com.gresk.modules.agenda.application.port.in;

import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;

import java.util.UUID;

public interface GetCalendarAuthorizationUrlUseCase {

    String execute(UUID promoterId, CalendarProvider provider);
}
