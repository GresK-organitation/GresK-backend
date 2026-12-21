package com.gresk.shared.domain;

import java.util.List;
import java.util.function.Function;

/** Una página de resultados y cuántos hay en total. */
public record PageResult<T>(List<T> content, PageQuery query, long total) {

    public PageResult {
        content = List.copyOf(content);
    }

    public <R> PageResult<R> map(Function<? super T, ? extends R> mapper) {
        return new PageResult<>(content.stream().<R>map(mapper).toList(), query, total);
    }
}
