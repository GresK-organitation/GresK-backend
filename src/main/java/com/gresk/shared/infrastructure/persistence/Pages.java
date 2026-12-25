package com.gresk.shared.infrastructure.persistence;

import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.function.Function;

/** Traduce entre la paginación del dominio y la de Spring Data. */
public final class Pages {

    private Pages() {}

    public static Pageable toPageable(PageQuery query) {
        return PageRequest.of(query.page(), query.size());
    }

    public static Pageable toPageable(PageQuery query, Sort sort) {
        return PageRequest.of(query.page(), query.size(), sort);
    }

    public static <E, T> PageResult<T> toResult(Page<E> page, PageQuery query, Function<? super E, ? extends T> mapper) {
        return new PageResult<>(page.getContent(), query, page.getTotalElements()).map(mapper);
    }
}
