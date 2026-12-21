package com.gresk.modules.tendencias.chronicle.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class DuplicateFeedSourceException extends ConflictException {
    public DuplicateFeedSourceException(String message) {
        super("DUPLICATE_FEED_SOURCE", message);
    }
}
