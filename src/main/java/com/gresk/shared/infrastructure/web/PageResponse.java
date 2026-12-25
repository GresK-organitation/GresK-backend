package com.gresk.shared.infrastructure.web;

import com.gresk.shared.domain.PageResult;

import java.util.List;

/** Respuesta paginada estándar de la API. {@code size} es el tamaño aplicado, ya recortado al máximo. */
public record PageResponse<T>(List<T> content, int page, int size, long total) {

    public static <T> PageResponse<T> of(PageResult<T> result) {
        return new PageResponse<>(result.content(), result.query().page(), result.query().size(), result.total());
    }
}
