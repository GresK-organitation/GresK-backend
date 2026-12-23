package com.gresk.modules.rider.domain.port.out;

import com.gresk.modules.rider.domain.exception.ChecklistAlreadyExistsException;
import com.gresk.modules.rider.domain.model.EventRiderChecklist;
import com.gresk.shared.domain.id.EventId;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChecklistRepository {

    /** @throws ChecklistAlreadyExistsException si otra petición acaba de crear el de ese evento */
    EventRiderChecklist save(EventRiderChecklist checklist);

    /** Cada evento tiene uno como mucho. */
    Optional<EventRiderChecklist> findByEvent(EventId eventId);

    /** Los de esos eventos que lo tengan, sin un orden concreto. */
    List<EventRiderChecklist> findByEvents(Collection<UUID> eventIds);
}
