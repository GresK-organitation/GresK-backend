package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.rider.domain.exception.ChecklistNotFoundException;
import com.gresk.modules.rider.domain.model.EventRiderChecklist;
import com.gresk.modules.rider.domain.port.out.ChecklistRepository;
import com.gresk.shared.domain.id.EventId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** El checklist de un concierto de la promotora. */
@Component
@RequiredArgsConstructor
class OwnedChecklists {

    private final ChecklistRepository checklists;
    private final EventApi events;

    /** Si el evento es de otra promotora, como si no existiera. */
    EventRiderChecklist find(UUID eventId, UUID promoterId) {
        events.getOwned(eventId, promoterId);
        return checklists.findByEvent(new EventId(eventId)).orElseThrow(() -> new ChecklistNotFoundException(eventId));
    }
}
