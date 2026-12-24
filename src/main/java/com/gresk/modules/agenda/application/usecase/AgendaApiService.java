package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.api.AgendaApi;
import com.gresk.modules.agenda.api.NewTask;
import com.gresk.modules.agenda.api.TaskView;
import com.gresk.modules.agenda.application.command.CreateAgendaEntryCommand;
import com.gresk.modules.agenda.application.port.in.CreateAgendaEntryUseCase;
import com.gresk.modules.agenda.domain.model.valueobject.EntryDetails;
import com.gresk.modules.agenda.domain.model.valueobject.EntryType;
import com.gresk.modules.agenda.domain.port.out.AgendaEntryRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class AgendaApiService implements AgendaApi {

    private final CreateAgendaEntryUseCase createEntry;
    private final AgendaEntryRepository entries;

    @Override
    public void addTask(NewTask task) {
        EntryDetails details = new EntryDetails(task.title(), task.description(), task.at(), null, false, task.color(), task.label(), null, null);
        createEntry.execute(new CreateAgendaEntryCommand(task.promoterId(), EntryType.TASK, details, null));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskView> findOpenTasks(UUID eventId, UUID promoterId, int limit) {
        return entries.findOpenTasks(eventId, PromoterId.of(promoterId), limit).stream()
                .map(task -> new TaskView(task.getId().value(), task.getDetails().title(), task.getDetails().startAt())).toList();
    }
}
