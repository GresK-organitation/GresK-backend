package com.gresk.modules.rider.domain.model.valueobject;

import com.gresk.modules.rider.api.RiderItemCategory;
import com.gresk.modules.rider.domain.model.RiderLineItem;

import java.time.Instant;
import java.util.UUID;

/**
 * Una necesidad del rider tal como se está confirmando para un concierto.
 *
 * @param itemId de qué ítem del rider salió; {@code null} en los checklists anteriores a que se guardara
 */
public record ChecklistEntry(UUID entryId, UUID itemId, RiderItemCategory category, String description, int quantity, boolean required,
                             boolean confirmed, Instant confirmedAt, String confirmedNotes) {

    public static ChecklistEntry from(RiderLineItem item) {
        LineItemRequest request = item.request();
        return new ChecklistEntry(UUID.randomUUID(), item.id(), request.category(), request.description(), request.quantity(),
                request.required(), false, null, null);
    }

    /** Pide lo mismo y en la misma cantidad. Pasar a opcional u obligatorio no invalida una confirmación. */
    public boolean asksTheSame(RiderLineItem item) {
        return isAbout(item) && quantity == item.request().quantity();
    }

    public boolean isAbout(RiderLineItem item) {
        return category == item.request().category() && description.equals(item.request().description());
    }

    public boolean isPending() {
        return required && !confirmed;
    }

    /** Lo confirma o, si ya lo estaba, lo deja pendiente. */
    public ChecklistEntry toggle(String notes) {
        return confirmed
                ? new ChecklistEntry(entryId, itemId, category, description, quantity, required, false, null, null)
                : new ChecklistEntry(entryId, itemId, category, description, quantity, required, true, Instant.now(), notes);
    }

    /** El mismo punto, enlazado al ítem actual y con su prioridad. */
    public ChecklistEntry linkedTo(RiderLineItem item) {
        return new ChecklistEntry(entryId, item.id(), category, description, quantity, item.request().required(),
                confirmed, confirmedAt, confirmedNotes);
    }
}
