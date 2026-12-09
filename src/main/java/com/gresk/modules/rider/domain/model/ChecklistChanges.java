package com.gresk.modules.rider.domain.model;

import java.util.List;

/** Diferencias entre un checklist y el rider del que salió, para avisar a la promotora. */
public record ChecklistChanges(List<String> added, List<String> changed, List<String> removed) {

    public boolean isEmpty() {
        return added.isEmpty() && changed.isEmpty() && removed.isEmpty();
    }
}
