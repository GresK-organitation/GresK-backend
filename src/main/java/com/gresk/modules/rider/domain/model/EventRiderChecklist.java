package com.gresk.modules.rider.domain.model;

import com.gresk.shared.domain.id.RiderId;
import java.util.HashMap;
import java.util.Map;
import com.gresk.shared.domain.id.EventId;
import com.gresk.modules.rider.domain.exception.ChecklistEntryNotFoundException;
import com.gresk.modules.rider.domain.model.valueobject.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class EventRiderChecklist {

    private final ChecklistId id;
    private final EventId     eventId;
    private RiderId           riderId;
    private final Instant     createdAt;

    private List<ChecklistEntry> items;
    private Instant              alertSentAt;
    private Instant              updatedAt;

    private EventRiderChecklist(ChecklistId id, EventId eventId, RiderId riderId,
                                List<ChecklistEntry> items, Instant alertSentAt,
                                Instant createdAt, Instant updatedAt) {
        this.id          = id;
        this.eventId     = eventId;
        this.riderId     = riderId;
        this.items       = items != null ? new ArrayList<>(items) : new ArrayList<>();
        this.alertSentAt = alertSentAt;
        this.createdAt   = createdAt;
        this.updatedAt   = updatedAt;
    }

    // ── Factories ────────────────────────────────────────────────────────────

    public static EventRiderChecklist create(EventId eventId, TechnicalRider rider) {
        Instant now   = Instant.now();
        List<ChecklistEntry> entries = generateEntries(rider);
        return new EventRiderChecklist(ChecklistId.generate(), eventId, rider.getId(),
                entries, null, now, now);
    }

    public static EventRiderChecklist reconstitute(ChecklistId id, EventId eventId, RiderId riderId,
                                                    List<ChecklistEntry> items, Instant alertSentAt,
                                                    Instant createdAt, Instant updatedAt) {
        return new EventRiderChecklist(id, eventId, riderId, items, alertSentAt, createdAt, updatedAt);
    }

    // ── Behavior ─────────────────────────────────────────────────────────────

    public void confirmEntry(UUID entryId, String notes) {
        int idx = findEntryIndex(entryId);
        items.set(idx, items.get(idx).confirm(notes));
        updatedAt = Instant.now();
    }

    public void unconfirmEntry(UUID entryId) {
        int idx = findEntryIndex(entryId);
        items.set(idx, items.get(idx).unconfirm());
        updatedAt = Instant.now();
    }

    public boolean isFullyConfirmed() {
        return items.stream().filter(ChecklistEntry::required).allMatch(ChecklistEntry::confirmed);
    }

    public int completionPercent() {
        long required  = items.stream().filter(ChecklistEntry::required).count();
        if (required == 0) return 100;
        long confirmed = items.stream().filter(e -> e.required() && e.confirmed()).count();
        return (int) (confirmed * 100L / required);
    }

    public void markAlertSent(Instant now) {
        this.alertSentAt = now;
        this.updatedAt   = now;
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private int findEntryIndex(UUID entryId) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).entryId().equals(entryId)) return i;
        }
        throw new ChecklistEntryNotFoundException(entryId.toString());
    }

    private static List<ChecklistEntry> generateEntries(TechnicalRider rider) {
        return new ArrayList<>(rider.getLineItems().stream().map(ChecklistEntry::from).toList());
    }

    /** Empareja cada ítem con su línea: por id y, si el rider es otro, por categoría y descripción. */
    private Map<UUID, ChecklistEntry> matches(TechnicalRider rider) {
        Map<UUID, ChecklistEntry> matched = new HashMap<>();
        List<ChecklistEntry> free = new ArrayList<>(items);
        for (RiderLineItem item : rider.getLineItems()) {
            free.stream().filter(e -> item.getId().equals(e.itemId())).findFirst()
                    .ifPresent(e -> { matched.put(item.getId(), e); free.remove(e); });
        }
        for (RiderLineItem item : rider.getLineItems()) {
            if (matched.containsKey(item.getId())) continue;
            free.stream()
                    .filter(e -> e.category() == item.getCategory() && e.description().equals(item.getDescription()))
                    .findFirst()
                    .ifPresent(e -> { matched.put(item.getId(), e); free.remove(e); });
        }
        return matched;
    }

    public ChecklistChanges changesAgainst(TechnicalRider rider) {
        Map<UUID, ChecklistEntry> matched = matches(rider);
        List<String> added = new ArrayList<>();
        List<String> changed = new ArrayList<>();
        for (RiderLineItem item : rider.getLineItems()) {
            ChecklistEntry entry = matched.get(item.getId());
            if (entry == null) added.add(item.getDescription());
            else if (!entry.asksTheSame(item) || entry.required() != item.isRequired()) changed.add(item.getDescription());
        }
        List<String> removed = items.stream().filter(e -> !matched.containsValue(e)).map(ChecklistEntry::description).toList();
        return new ChecklistChanges(added, changed, removed);
    }

    /** Pone el checklist al día con el rider (el mismo u otro) sin perder lo confirmado que no ha cambiado. */
    public void syncWith(TechnicalRider rider) {
        Map<UUID, ChecklistEntry> matched = matches(rider);
        List<ChecklistEntry> next = new ArrayList<>();
        for (RiderLineItem item : rider.getLineItems()) {
            ChecklistEntry entry = matched.get(item.getId());
            if (entry == null || !entry.asksTheSame(item)) {
                next.add(ChecklistEntry.from(item));
            } else {
                next.add(new ChecklistEntry(entry.entryId(), item.getId(), entry.category(), entry.description(),
                        entry.quantity(), item.isRequired(), entry.confirmed(), entry.confirmedAt(), entry.confirmedNotes()));
            }
        }
        this.items     = next;
        this.riderId   = rider.getId();
        this.updatedAt = Instant.now();
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public ChecklistId           getId()          { return id; }
    public EventId               getEventId()     { return eventId; }
    public RiderId               getRiderId()     { return riderId; }
    public List<ChecklistEntry>  getItems()       { return List.copyOf(items); }
    public Instant               getAlertSentAt() { return alertSentAt; }
    public Instant               getCreatedAt()   { return createdAt; }
    public Instant               getUpdatedAt()   { return updatedAt; }
}
