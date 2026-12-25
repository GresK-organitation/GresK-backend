package com.gresk.shared.domain;

import com.gresk.shared.domain.exception.ValidationException;

/** Página que se pide a un repositorio: {@code page} empieza en 0. */
public record PageQuery(int page, int size) {

    /** Máximo de resultados que un cliente puede pedir de una vez. */
    public static final int MAX_SIZE = 100;

    public PageQuery {
        if (page < 0) throw new ValidationException("INVALID_PAGE", "La página no puede ser negativa.");
        if (size < 1) throw new ValidationException("INVALID_PAGE", "El tamaño de página debe ser mayor que 0.");
    }

    /** Página pedida por un cliente: un tamaño mayor que {@link #MAX_SIZE} se recorta. */
    public static PageQuery of(int page, int size) {
        return new PageQuery(page, Math.min(size, MAX_SIZE));
    }

    /** Límite de un listado sin páginas (rankings), entre 1 y {@link #MAX_SIZE}. */
    public static int limit(int requested) {
        return Math.min(Math.max(requested, 1), MAX_SIZE);
    }

    /** Los primeros {@code limit} resultados, para consultas internas con un tope propio. */
    public static PageQuery first(int limit) {
        return new PageQuery(0, limit);
    }

    public long offset() {
        return (long) page * size;
    }
}
