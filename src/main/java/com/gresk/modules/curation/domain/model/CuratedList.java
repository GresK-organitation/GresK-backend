package com.gresk.modules.curation.domain.model;

import com.gresk.modules.curation.domain.exception.DuplicateListItemException;
import com.gresk.modules.curation.domain.exception.InvalidCuratedListException;
import com.gresk.modules.curation.domain.exception.ListItemNotFoundException;
import com.gresk.shared.domain.id.UserId;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Una lista con tema ("Mejores conciertos de jazz 2025") de reseñas y entradas de diario, que se puede compartir y seguir.
 * Guarda solo el tipo y el id de cada elemento: nunca carga ni cambia la reseña o la entrada.
 */
public final class CuratedList {

    private static final int MAX_TITLE_LENGTH = 120;
    private static final int MAX_DESCRIPTION_LENGTH = 500;
    private static final int MAX_ITEMS = 200;

    private final CuratedListId id;
    private final UserId ownerId;
    private final Instant createdAt;
    private String title;
    private String description;
    private ListVisibility visibility;
    private List<CuratedListItem> items;
    private Instant updatedAt;

    private CuratedList(CuratedListId id, UserId ownerId, Instant createdAt, String title, String description, ListVisibility visibility,
                        List<CuratedListItem> items, Instant updatedAt) {
        this.id = Objects.requireNonNull(id);
        this.ownerId = Objects.requireNonNull(ownerId);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.visibility = Objects.requireNonNull(visibility);
        this.updatedAt = Objects.requireNonNull(updatedAt);
        this.title = validTitle(title);
        this.description = validDescription(description);
        this.items = new ArrayList<>(items);
    }

    /** @param visibility si falta, privada */
    public static CuratedList create(UserId ownerId, String title, String description, ListVisibility visibility) {
        Instant now = Instant.now();
        return new CuratedList(CuratedListId.generate(), ownerId, now, title, description,
                visibility == null ? ListVisibility.PRIVATE : visibility, List.of(), now);
    }

    public static CuratedList reconstitute(CuratedListId id, UserId ownerId, Instant createdAt, String title, String description,
                                           ListVisibility visibility, List<CuratedListItem> items, Instant updatedAt) {
        return new CuratedList(id, ownerId, createdAt, title, description, visibility, items, updatedAt);
    }

    public void rename(String newTitle, String newDescription) {
        title = validTitle(newTitle);
        description = validDescription(newDescription);
        updatedAt = Instant.now();
    }

    public void changeVisibility(ListVisibility newVisibility) {
        visibility = Objects.requireNonNull(newVisibility);
        updatedAt = Instant.now();
    }

    /** Lo añade al final. */
    public CuratedListItem addItem(ListedEntryType entryType, UUID entryId) {
        if (items.stream().anyMatch(item -> item.refersTo(entryType, entryId))) throw new DuplicateListItemException();
        if (items.size() >= MAX_ITEMS) throw new InvalidCuratedListException("Una lista admite hasta " + MAX_ITEMS + " elementos");
        CuratedListItem item = CuratedListItem.create(entryType, entryId, items.size());
        items.add(item);
        updatedAt = Instant.now();
        return item;
    }

    public void removeItem(CuratedListItemId itemId) {
        if (!items.removeIf(item -> item.id().equals(itemId))) throw new ListItemNotFoundException();
        place(items);
    }

    /** @param orderedIds todos los elementos, una vez cada uno, en el orden nuevo */
    public void reorder(List<CuratedListItemId> orderedIds) {
        Map<CuratedListItemId, CuratedListItem> byId = items.stream().collect(Collectors.toMap(CuratedListItem::id, item -> item));
        if (orderedIds.size() != items.size() || !Set.copyOf(orderedIds).equals(byId.keySet())) {
            throw new InvalidCuratedListException("La lista ha cambiado mientras la ordenabas. Vuelve a cargarla");
        }
        place(orderedIds.stream().map(byId::get).toList());
    }

    public boolean belongsTo(UserId userId) {
        return ownerId.equals(userId);
    }

    public boolean isPublic() {
        return visibility == ListVisibility.PUBLIC;
    }

    /** Numera los elementos en ese orden, desde 0 y sin huecos. */
    private void place(List<CuratedListItem> ordered) {
        List<CuratedListItem> placed = new ArrayList<>(ordered.size());
        for (CuratedListItem item : ordered) placed.add(item.withPosition(placed.size()));
        items = placed;
        updatedAt = Instant.now();
    }

    private static String validTitle(String title) {
        if (title == null || title.isBlank()) throw new InvalidCuratedListException("Ponle un título a la lista");
        if (title.length() > MAX_TITLE_LENGTH) {
            throw new InvalidCuratedListException("El título no puede superar " + MAX_TITLE_LENGTH + " caracteres");
        }
        return title.strip();
    }

    private static String validDescription(String description) {
        if (description == null || description.isBlank()) return null;
        if (description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new InvalidCuratedListException("La descripción no puede superar " + MAX_DESCRIPTION_LENGTH + " caracteres");
        }
        return description.strip();
    }

    public CuratedListId getId() { return id; }
    public UserId getOwnerId() { return ownerId; }
    public Instant getCreatedAt() { return createdAt; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public ListVisibility getVisibility() { return visibility; }
    public List<CuratedListItem> getItems() { return List.copyOf(items); }
    public Instant getUpdatedAt() { return updatedAt; }
}
