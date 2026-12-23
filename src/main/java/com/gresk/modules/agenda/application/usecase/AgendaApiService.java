package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.api.AgendaApi;
import com.gresk.modules.agenda.api.NewTask;
import com.gresk.modules.agenda.application.command.CreateAgendaEntryCommand;
import com.gresk.modules.agenda.application.port.in.CreateAgendaEntryUseCase;
import com.gresk.modules.agenda.domain.model.valueobject.EntryDetails;
import com.gresk.modules.agenda.domain.model.valueobject.EntryType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
class AgendaApiService implements AgendaApi {

    private final CreateAgendaEntryUseCase createEntry;

    @Override
    public void addTask(NewTask task) {
        EntryDetails details = new EntryDetails(task.title(), task.description(), task.at(), null, false, task.color(), task.label(), null, null);
        createEntry.execute(new CreateAgendaEntryCommand(task.promoterId(), EntryType.TASK, details, null));
    }
}
