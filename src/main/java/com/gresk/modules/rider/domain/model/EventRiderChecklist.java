package com.gresk.modules.rider.domain.model;

import com.gresk.modules.rider.domain.exception.ChecklistEntryNotFoundException;
import com.gresk.modules.rider.domain.model.valueobject.ChecklistChanges;
import com.gresk.modules.rider.domain.model.valueobject.ChecklistEntry;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.RiderId;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

/**
 * Lo que hay que confirmar del rider para un concierto. Es una copia: los cambios del rider no llegan solos, se avisan con
 * {@link #changesAgainst} y se aplican con {@link #syncWith}.
 */
@Getter
public final class EventRiderChecklist {

    private final ChecklistId id;
    private final EventId eventId;
    private final Instant createdAt;
    private RiderId riderId;
    private List<ChecklistEntry> items;
    private Instant alertSentAt;
    private Instant updatedAt;

    private EventRiderChecklist(ChecklistId id, EventId eventId, RiderId riderId, List<ChecklistEntry> items, Instant alertSentAt,
                                Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.eventId = eventId;
        this.riderId = riderId;
        this.items = List.copyOf(items);
        this.alertSentAt = alertSentAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /** El rider tiene que estar listo. */
    public static EventRiderChecklist create(EventId eventId, Rider rider) {
        rider.requireReadyForEvent();
        Instant now = Instant.now();
        return new EventRiderChecklist(ChecklistId.generate(), eventId, rider.getId(),
                rider.getLineItems().stream().map(ChecklistEntry::from).toList(), null, now, now);
    }

    public static EventRiderChecklist reconstitute(ChecklistId id, EventId eventId, RiderId riderId, List<ChecklistEntry> items,
                                                   Instant alertSentAt, Instant createdAt, Instant updatedAt) {
        return new EventRiderChecklist(id, eventId, riderId, items, alertSentAt, createdAt, updatedAt);
    }

    /** Confirma un punto o, si ya lo estaba, lo deja pendiente. */
    public void toggleEntry(UUID entryId, String notes) {
        if (items.stream().noneMatch(entry -> entry.entryId().equals(entryId))) throw new ChecklistEntryNotFoundException(entryId);
        this.items = items.stream().map(entry -> entry.entryId().equals(entryId) ? entry.toggle(notes) : entry).toList();
        this.updatedAt = Instant.now();
    }

    /** Lo obligatorio que falta por confirmar. */
    public int pendingCount() {
        return (int) items.stream().filter(ChecklistEntry::isPending).count();
    }

    public int requiredCount() {
        return (int) items.stream().filter(ChecklistEntry::required).count();
    }

    /** Solo cuenta lo obligatorio: sin nada obligatorio, está al 100 %. */
    public int completionPercent() {
        int required = requiredCount();
        return required == 0 ? 100 : (required - pendingCount()) * 100 / required;
    }

    public boolean needsAlert() {
        return alertSentAt == null && pendingCount() > 0;
    }

    public void markAlertSent() {
        this.alertSentAt = Instant.now();
        this.updatedAt = alertSentAt;
    }

    public ChecklistChanges changesAgainst(Rider rider) {
        Map<UUID, ChecklistEntry> matched = match(rider);
        List<String> added = new ArrayList<>();
        List<String> changed = new ArrayList<>();
        for (RiderLineItem item : rider.getLineItems()) {
            ChecklistEntry entry = matched.get(item.id());
            if (entry == null) added.add(item.request().description());
            else if (!entry.asksTheSame(item) || entry.required() != item.request().required()) changed.add(item.request().description());
        }
        List<String> removed = items.stream().filter(entry -> !matched.containsValue(entry)).map(ChecklistEntry::description).toList();
        return new ChecklistChanges(added, changed, removed);
    }

    /** Lo pone al día con su rider, o lo cambia por otro que esté listo, sin perder lo confirmado que no ha cambiado. */
    public void syncWith(Rider rider) {
        if (!rider.getId().equals(riderId)) rider.requireReadyForEvent();
        Map<UUID, ChecklistEntry> matched = match(rider);
        this.items = rider.getLineItems().stream().map(item -> {
            ChecklistEntry entry = matched.get(item.id());
            return entry != null && entry.asksTheSame(item) ? entry.linkedTo(item) : ChecklistEntry.from(item);
        }).toList();
        this.riderId = rider.getId();
        this.updatedAt = Instant.now();
    }

    /** Empareja cada ítem con su punto: por id y, si el rider es otro, por lo que pide. */
    private Map<UUID, ChecklistEntry> match(Rider rider) {
        Map<UUID, ChecklistEntry> matched = new HashMap<>();
        List<ChecklistEntry> free = new ArrayList<>(items);
        BiConsumer<RiderLineItem, Predicate<ChecklistEntry>> take = (item, criterion) ->
                free.stream().filter(criterion).findFirst().ifPresent(entry -> {
                    matched.put(item.id(), entry);
                    free.remove(entry);
                });
        rider.getLineItems().forEach(item -> take.accept(item, entry -> item.id().equals(entry.itemId())));
        rider.getLineItems().stream().filter(item -> !matched.containsKey(item.id()))
                .forEach(item -> take.accept(item, entry -> entry.isAbout(item)));
        return matched;
    }
}
