package com.gresk.modules.agenda.application.port.in;

import com.gresk.modules.agenda.application.command.DeleteAgendaEntryCommand;

public interface DeleteAgendaEntryUseCase {

    void execute(DeleteAgendaEntryCommand command);
}
