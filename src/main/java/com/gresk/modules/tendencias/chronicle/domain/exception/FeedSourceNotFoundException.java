package com.gresk.modules.tendencias.chronicle.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class FeedSourceNotFoundException extends NotFoundException {
    public FeedSourceNotFoundException(String message) {
        super("FEED_SOURCE_NOT_FOUND", message);
    }
}
