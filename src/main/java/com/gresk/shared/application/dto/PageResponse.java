package com.gresk.shared.application.dto;

import com.gresk.shared.domain.PageResult;

import java.util.List;

public record PageResponse<T>(
        List<T> content,
        long totalElements,
        int page,
        int size,
        int totalPages
) {
    public static <T> PageResponse<T> of(PageResult<T> result) {
        int size = result.query().size();
        return new PageResponse<>(result.content(), result.total(), result.query().page(), size,
                (int) Math.ceil((double) result.total() / size));
    }
}
