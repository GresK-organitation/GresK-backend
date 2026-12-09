package com.gresk.modules.tastemaker.infrastructure.persistence.mapper;

import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.RecommendationAttribution;
import com.gresk.modules.tastemaker.domain.model.RecommendationId;
import com.gresk.modules.tastemaker.domain.model.SponsorshipInfo;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.infrastructure.persistence.entity.RecommendationAttributionEntity;
import com.gresk.modules.tastemaker.infrastructure.persistence.entity.RecommendationEntity;
import org.springframework.stereotype.Component;

@Component
public class RecommendationMapper {

    public Recommendation toDomain(RecommendationEntity e) {
        SponsorshipInfo sponsorship = e.isSponsored()
                ? new SponsorshipInfo(true, e.getSponsorName())
                : SponsorshipInfo.ORGANIC;

        return Recommendation.reconstitute(
                RecommendationId.of(e.getId()),
                TastemakerId.of(e.getTastemakerId()),
                e.getTargetType(),
                e.getTargetId(),
                e.getNote(),
                sponsorship,
                e.getStatus(),
                e.isConflictOfInterest(),
                e.getCreatedAt(),
                e.getPublishedAt(),
                e.getRetractedAt(),
                e.getUpdatedAt()
        );
    }

    public RecommendationEntity toEntity(Recommendation recommendation) {
        SponsorshipInfo sponsorship = recommendation.getSponsorship();
        return RecommendationEntity.builder()
                .id(recommendation.getId().value())
                .tastemakerId(recommendation.getTastemakerId().value())
                .targetType(recommendation.getTargetType())
                .targetId(recommendation.getTargetId())
                .note(recommendation.getNote())
                .sponsored(sponsorship.sponsored())
                .sponsorName(sponsorship.sponsorName())
                .status(recommendation.getStatus())
                .conflictOfInterest(recommendation.isConflictOfInterest())
                .createdAt(recommendation.getCreatedAt())
                .publishedAt(recommendation.getPublishedAt())
                .retractedAt(recommendation.getRetractedAt())
                .updatedAt(recommendation.getUpdatedAt())
                .build();
    }

    public RecommendationAttribution toDomain(RecommendationAttributionEntity e) {
        return new RecommendationAttribution(
                e.getId(),
                RecommendationId.of(e.getRecommendationId()),
                TastemakerId.of(e.getTastemakerId()),
                e.getTicketId(),
                e.getUserId(),
                e.getEventId(),
                e.getAttributedAt()
        );
    }

    public RecommendationAttributionEntity toEntity(RecommendationAttribution attribution) {
        return RecommendationAttributionEntity.builder()
                .id(attribution.id())
                .recommendationId(attribution.recommendationId().value())
                .tastemakerId(attribution.tastemakerId().value())
                .ticketId(attribution.ticketId())
                .userId(attribution.userId())
                .eventId(attribution.eventId())
                .attributedAt(attribution.attributedAt())
                .build();
    }
}
