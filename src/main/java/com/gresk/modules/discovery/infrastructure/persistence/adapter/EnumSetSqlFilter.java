package com.gresk.modules.discovery.infrastructure.persistence.adapter;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Construye el parámetro CSV que usan las consultas nativas de discovery para el patrón
 * {@code (:xCsv = '' OR col = ANY(string_to_array(:xCsv, ',')))} — sin filtro cuando el
 * conjunto está vacío. Compartido entre {@code ArtistSearchPersistenceAdapter} y
 * {@code NearbyEventPersistenceAdapter} para no reimplementar la misma conversión dos veces.
 */
public final class EnumSetSqlFilter {

    private EnumSetSqlFilter() {
    }

    public static String toCsv(Set<? extends Enum<?>> values) {
        return values.isEmpty() ? "" : values.stream().map(Enum::name).collect(Collectors.joining(","));
    }
}
