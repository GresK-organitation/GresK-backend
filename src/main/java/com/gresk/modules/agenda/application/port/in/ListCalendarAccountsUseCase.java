package com.gresk.modules.agenda.application.port.in;

import com.gresk.modules.agenda.domain.model.CalendarSyncAccount;

import java.util.List;
import java.util.UUID;

public interface ListCalendarAccountsUseCase {

    /** Como mucho una por proveedor, salvo restos de antes. */
    List<CalendarSyncAccount> execute(UUID promoterId);
}
