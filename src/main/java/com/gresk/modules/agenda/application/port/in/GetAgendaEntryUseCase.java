package com.gresk.modules.agenda.application.port.in;

import com.gresk.modules.agenda.domain.model.AgendaEntry;

import java.util.UUID;

public interface GetAgendaEntryUseCase {

    AgendaEntry execute(UUID entryId, UUID promoterId);
}
