package com.gresk.modules.discovery.infrastructure.persistence;

public interface EventRatingRow {
    String getEventId();
    Double getAvgOverall();
    Long getReviewCount();
}
