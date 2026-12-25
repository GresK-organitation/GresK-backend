package com.gresk.modules.rider.application.port.in;

import com.gresk.modules.rider.domain.model.EventRiderChecklist;

import java.util.UUID;

/** Confirma un punto del checklist o, si ya lo estaba, lo deja pendiente. */
public interface ToggleChecklistEntryUseCase {

    EventRiderChecklist execute(UUID eventId, UUID entryId, UUID promoterId, String notes);
}
