package com.gresk.modules.rider.domain.model.valueobject;

import java.util.List;

/** En qué ha cambiado un rider desde que se generó o se puso al día un checklist. Cada lista lleva las descripciones de los ítems. */
public record ChecklistChanges(List<String> added, List<String> changed, List<String> removed) {

    public static final ChecklistChanges NONE = new ChecklistChanges(List.of(), List.of(), List.of());
}
