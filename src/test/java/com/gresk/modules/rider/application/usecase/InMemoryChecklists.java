package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.domain.model.EventRiderChecklist;
import com.gresk.modules.rider.domain.port.out.ChecklistRepository;
import com.gresk.shared.domain.id.EventId;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

class InMemoryChecklists implements ChecklistRepository {

    private final Map<UUID, EventRiderChecklist> saved = new HashMap<>();

    @Override
    public EventRiderChecklist save(EventRiderChecklist checklist) {
        saved.put(checklist.getEventId().value(), checklist);
        return checklist;
    }

    @Override
    public Optional<EventRiderChecklist> findByEvent(EventId eventId) {
        return Optional.ofNullable(saved.get(eventId.value()));
    }

    @Override
    public List<EventRiderChecklist> findByEvents(Collection<UUID> eventIds) {
        return eventIds.stream().filter(saved::containsKey).map(saved::get).toList();
    }
}
