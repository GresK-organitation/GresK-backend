package com.gresk.modules.curation.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Un elemento de una lista: una reseña o una entrada del diario, por su id. */
public record CuratedListItem(CuratedListItemId id, ListedEntryType entryType, UUID entryId, int position, Instant addedAt) {

    public CuratedListItem {
        Objects.requireNonNull(id);
        Objects.requireNonNull(entryType);
        Objects.requireNonNull(entryId);
        Objects.requireNonNull(addedAt);
        if (position < 0) throw new IllegalArgumentException("La posición no puede ser negativa");
    }

    static CuratedListItem create(ListedEntryType entryType, UUID entryId, int position) {
        return new CuratedListItem(CuratedListItemId.generate(), entryType, entryId, position, Instant.now());
    }

    CuratedListItem withPosition(int newPosition) {
        return new CuratedListItem(id, entryType, entryId, newPosition, addedAt);
    }

    boolean refersTo(ListedEntryType type, UUID entry) {
        return entryType == type && entryId.equals(entry);
    }
}
