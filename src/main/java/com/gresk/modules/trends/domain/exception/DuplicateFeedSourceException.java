package com.gresk.modules.trends.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

/** Ese feed ya está registrado, en cualquier estado. */
public class DuplicateFeedSourceException extends ConflictException {

    public DuplicateFeedSourceException(String feedUrl) {
        super("DUPLICATE_FEED_SOURCE", "Feed source already registered: " + feedUrl);
    }
}
