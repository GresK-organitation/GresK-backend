package com.gresk.modules.email.domain.model.valueobject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Qué cambia de una versión del rider a la siguiente. Lo añadido y lo quitado van como {@code "clave: valor"}. */
public record RiderDiff(List<String> added, List<String> removed, List<FieldChange> modified) {

    public RiderDiff {
        added = added == null ? List.of() : List.copyOf(added);
        removed = removed == null ? List.of() : List.copyOf(removed);
        modified = modified == null ? List.of() : List.copyOf(modified);
    }

    public static RiderDiff between(Map<String, Object> previous, Map<String, Object> next) {
        List<String> added = new ArrayList<>();
        List<FieldChange> modified = new ArrayList<>();
        next.forEach((key, value) -> {
            if (!previous.containsKey(key)) {
                added.add(key + ": " + value);
            } else if (!String.valueOf(previous.get(key)).equals(String.valueOf(value))) {
                modified.add(new FieldChange(key, String.valueOf(previous.get(key)), String.valueOf(value)));
            }
        });
        List<String> removed = previous.keySet().stream().filter(key -> !next.containsKey(key)).map(key -> key + ": " + previous.get(key)).toList();
        return new RiderDiff(added, removed, modified);
    }

    public record FieldChange(String field, String oldValue, String newValue) {}
}
