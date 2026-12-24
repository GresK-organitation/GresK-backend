package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.api.AgendaApi;
import com.gresk.modules.agenda.api.NewTask;
import com.gresk.modules.agenda.api.TaskView;
import com.gresk.modules.agenda.domain.model.AgendaEntry;
import com.gresk.modules.agenda.domain.model.AgendaEntryId;
import com.gresk.modules.agenda.domain.model.valueobject.EntryDetails;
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

    private final AgendaEntryRepository entries;

    @Override
    @Transactional
    public void addTask(NewTask task) {
        AgendaEntryId id = new AgendaEntryId(task.id());
        if (entries.findById(id).isPresent()) return;
        EntryDetails details = new EntryDetails(task.title(), task.description(), task.at(), null, false, task.color(), task.label(), null, null);
        entries.save(AgendaEntry.task(id, PromoterId.of(task.promoterId()), details));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskView> findOpenTasks(UUID eventId, UUID promoterId, int limit) {
        return entries.findOpenTasks(eventId, PromoterId.of(promoterId), limit).stream()
                .map(task -> new TaskView(task.getId().value(), task.getDetails().title(), task.getDetails().startAt())).toList();
    }
}
