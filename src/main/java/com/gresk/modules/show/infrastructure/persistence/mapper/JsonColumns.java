package com.gresk.modules.show.infrastructure.persistence.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.UncheckedIOException;
import java.util.List;

/** Columnas {@code jsonb}. Si una no se puede leer, falla: devolverla vacía acabaría borrando lo que había al guardar. */
@Component("showJsonColumns")
@RequiredArgsConstructor
class JsonColumns {

    private final ObjectMapper json;

    String write(Object value) {
        try {
            return json.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new UncheckedIOException(e);
        }
    }

    <T> List<T> readList(String column, TypeReference<List<T>> type) {
        if (column == null) return List.of();
        try {
            return json.readValue(column, type);
        } catch (JsonProcessingException e) {
            throw new UncheckedIOException(e);
        }
    }
}
