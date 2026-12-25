package com.gresk.modules.trends.infrastructure.persistence.mapper;

import com.gresk.modules.trends.domain.model.FeedSource;
import com.gresk.modules.trends.domain.model.FeedSourceId;
import com.gresk.modules.trends.infrastructure.persistence.entity.FeedSourceEntity;
import org.springframework.stereotype.Component;

@Component
public class FeedSourceEntityMapper {

    public FeedSourceEntity toEntity(FeedSource source) {
        return FeedSourceEntity.builder()
                .id(source.getId().value())
                .name(source.getName())
                .feedUrl(source.getFeedUrl())
                .sourceUrl(source.getSourceUrl())
                .requestedAt(source.getRequestedAt())
                .status(source.getStatus())
                .reviewedBy(source.getReviewedBy())
                .reviewedAt(source.getReviewedAt())
                .lastFetchedAt(source.getLastFetchedAt())
                .build();
    }

    public FeedSource toDomain(FeedSourceEntity entity) {
        return FeedSource.reconstitute()
                .id(FeedSourceId.of(entity.getId()))
                .name(entity.getName())
                .feedUrl(entity.getFeedUrl())
                .sourceUrl(entity.getSourceUrl())
                .requestedAt(entity.getRequestedAt())
                .status(entity.getStatus())
                .reviewedBy(entity.getReviewedBy())
                .reviewedAt(entity.getReviewedAt())
                .lastFetchedAt(entity.getLastFetchedAt())
                .build();
    }
}
