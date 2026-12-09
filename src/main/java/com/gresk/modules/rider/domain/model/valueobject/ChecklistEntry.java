package com.gresk.modules.rider.domain.model.valueobject;

import com.gresk.modules.rider.domain.model.RiderItemCategory;
import com.gresk.modules.rider.domain.model.RiderLineItem;

import java.time.Instant;
import java.util.UUID;

/** Una necesidad del rider tal como se está confirmando para un show. itemId: de qué ítem del rider salió. */
public record ChecklistEntry(
        UUID entryId,
        UUID itemId,
        RiderItemCategory category,
        String description,
        int quantity,
        boolean required,
        boolean confirmed,
        Instant confirmedAt,
        String confirmedNotes
) {
    public ChecklistEntry {
        if (entryId == null) entryId = UUID.randomUUID();
        if (category == null) throw new IllegalArgumentException("ChecklistEntry category cannot be null");
        if (description == null || description.isBlank()) throw new IllegalArgumentException("ChecklistEntry description cannot be blank");
        if (quantity <= 0) quantity = 1;
    }

    public static ChecklistEntry from(RiderLineItem item) {
        return new ChecklistEntry(UUID.randomUUID(), item.getId(), item.getCategory(), item.getDescription(),
                item.getQuantity(), item.isRequired(), false, null, null);
    }

    /** Lo que se pide es lo mismo (que pase a opcional u obligatorio no invalida una confirmación). */
    public boolean asksTheSame(RiderLineItem item) {
        return category == item.getCategory() && quantity == item.getQuantity()
                && description.equals(item.getDescription());
    }

    public ChecklistEntry confirm(String notes) {
        return new ChecklistEntry(entryId, itemId, category, description, quantity, required, true, Instant.now(), notes);
    }

    public ChecklistEntry unconfirm() {
        return new ChecklistEntry(entryId, itemId, category, description, quantity, required, false, null, null);
    }
}
