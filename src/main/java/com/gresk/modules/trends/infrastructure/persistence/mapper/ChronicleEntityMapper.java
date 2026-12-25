package com.gresk.modules.trends.infrastructure.persistence.mapper;

import com.gresk.modules.trends.domain.model.Chronicle;
import com.gresk.modules.trends.domain.model.ChronicleExcerpt;
import com.gresk.modules.trends.domain.model.ChronicleId;
import com.gresk.modules.trends.domain.model.FeedSourceId;
import com.gresk.modules.trends.domain.model.SourceAttribution;
import com.gresk.modules.trends.infrastructure.persistence.entity.ChronicleEntity;
import org.springframework.stereotype.Component;

@Component
public class ChronicleEntityMapper {

    public ChronicleEntity toEntity(Chronicle chronicle) {
        return ChronicleEntity.builder()
                .id(chronicle.getId().value())
                .feedSourceId(chronicle.getFeedSourceId().value())
                .guid(chronicle.getGuid())
                .title(chronicle.getTitle())
                .excerpt(chronicle.getExcerpt().value())
                .link(chronicle.getLink())
                .sourceName(chronicle.getSource().sourceName())
                .sourceUrl(chronicle.getSource().sourceUrl())
                .originalPublishedAt(chronicle.getOriginalPublishedAt())
                .ingestedAt(chronicle.getIngestedAt())
                .status(chronicle.getStatus())
                .build();
    }

    public Chronicle toDomain(ChronicleEntity entity) {
        return Chronicle.reconstitute()
                .id(ChronicleId.of(entity.getId()))
                .feedSourceId(FeedSourceId.of(entity.getFeedSourceId()))
                .guid(entity.getGuid())
                .title(entity.getTitle())
                .excerpt(new ChronicleExcerpt(entity.getExcerpt()))
                .link(entity.getLink())
                .source(new SourceAttribution(entity.getSourceName(), entity.getSourceUrl()))
                .originalPublishedAt(entity.getOriginalPublishedAt())
                .ingestedAt(entity.getIngestedAt())
                .status(entity.getStatus())
                .build();
    }
}
