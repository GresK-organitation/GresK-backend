package com.gresk.modules.agenda.application.port.in;

import com.gresk.modules.agenda.application.command.CreateAgendaEntryCommand;
import com.gresk.modules.agenda.domain.model.AgendaEntry;

public interface CreateAgendaEntryUseCase {

    AgendaEntry execute(CreateAgendaEntryCommand command);
}
