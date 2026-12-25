package com.gresk.modules.trends.domain.exception;

import com.gresk.modules.trends.domain.model.FeedSourceId;
import com.gresk.shared.domain.exception.NotFoundException;

public class FeedSourceNotFoundException extends NotFoundException {

    public FeedSourceNotFoundException(FeedSourceId id) {
        super("FEED_SOURCE_NOT_FOUND", "Feed source not found: " + id.value());
    }
}
