package com.gresk.shared.domain;

import com.gresk.shared.domain.exception.ValidationException;

/** Página que se pide a un repositorio: {@code page} empieza en 0. */
public record PageQuery(int page, int size) {

    public PageQuery {
        if (page < 0) throw new ValidationException("INVALID_PAGE", "La página no puede ser negativa.");
        if (size < 1) throw new ValidationException("INVALID_PAGE", "El tamaño de página debe ser mayor que 0.");
    }

    public static PageQuery of(int page, int size) {
        return new PageQuery(page, size);
    }

    /** Los primeros {@code limit} resultados, para consultas internas con un tope propio. */
    public static PageQuery first(int limit) {
        return new PageQuery(0, limit);
    }

    public long offset() {
        return (long) page * size;
    }
}
