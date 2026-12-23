package com.gresk.modules.agenda.domain.port.out;

import com.gresk.modules.agenda.domain.model.CalendarEventMapping;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccountId;

import java.util.Collection;
import java.util.List;

public interface CalendarEventMappingRepository {

    void save(CalendarEventMapping mapping);

    List<CalendarEventMapping> findByExternalIds(CalendarSyncAccountId accountId, Collection<String> externalEventIds);

    void delete(CalendarEventMapping mapping);

    void deleteByAccount(CalendarSyncAccountId accountId);
}
