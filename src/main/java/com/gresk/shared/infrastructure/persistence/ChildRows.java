package com.gresk.shared.infrastructure.persistence;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

/** Filas hijas de un agregado que se guarda entero. */
public final class ChildRows {

    private ChildRows() {}

    /**
     * Deja {@code current} con las filas de {@code wanted}, en su orden: las que ya estaban se actualizan en su sitio, las nuevas se
     * añaden y las que faltan se quitan. Solo reconoce las que ya cuelgan de este agregado, así que un id de otro no lo toca.
     *
     * @param update copia en la fila guardada lo que cambia de la otra
     * @param adopt  cuelga una fila nueva de este agregado
     */
    public static <E, K> void replace(List<E> current, List<E> wanted, Function<E, K> id, BiConsumer<E, E> update, UnaryOperator<E> adopt) {
        Map<K, E> saved = current.stream().collect(Collectors.toMap(id, Function.identity()));
        List<E> rows = wanted.stream().map(row -> {
            E existing = saved.get(id.apply(row));
            if (existing == null) return adopt.apply(row);
            update.accept(existing, row);
            return existing;
        }).toList();
        current.clear();
        current.addAll(rows);
    }

    /** Lo mismo para una lista de valores sin id propio: solo se reescribe si cambia algo. */
    public static <V> void replaceValues(List<V> current, List<V> wanted) {
        if (List.copyOf(current).equals(wanted)) return;
        current.clear();
        current.addAll(wanted);
    }

    /** Lo mismo para un conjunto de valores: se quitan los que sobran y se añaden los que faltan. */
    public static <V> void replaceValues(Set<V> current, Set<V> wanted) {
        current.retainAll(wanted);
        current.addAll(wanted);
    }
}
