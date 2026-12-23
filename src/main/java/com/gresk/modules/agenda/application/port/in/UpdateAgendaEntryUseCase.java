package com.gresk.modules.agenda.application.port.in;

import com.gresk.modules.agenda.application.command.UpdateAgendaEntryCommand;
import com.gresk.modules.agenda.domain.model.AgendaEntry;

public interface UpdateAgendaEntryUseCase {

    /** Devuelve la entrada que queda con los datos nuevos: puede ser otra si solo se cambia parte de una serie. */
    AgendaEntry execute(UpdateAgendaEntryCommand command);
}
