package com.gresk.modules.tastemaker.infrastructure.persistence.mapper;

import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.RecommendationId;
import com.gresk.modules.tastemaker.domain.model.SponsorshipInfo;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.infrastructure.persistence.entity.RecommendationEntity;
import com.gresk.modules.tastemaker.infrastructure.persistence.entity.TastemakerProfileEntity;
import com.gresk.shared.domain.id.AccountId;
import org.springframework.stereotype.Component;

@Component
public class TastemakerEntityMapper {

    public TastemakerProfile toDomain(TastemakerProfileEntity entity) {
        return TastemakerProfile.reconstitute(TastemakerId.of(entity.getId()), AccountId.of(entity.getAccountId()), entity.getType(),
                entity.getDisplayName(), entity.getBio(), entity.getStatus(), entity.getCreatedAt(), entity.getVerifiedAt(), entity.getUpdatedAt());
    }

    public TastemakerProfileEntity toEntity(TastemakerProfile tastemaker) {
        return TastemakerProfileEntity.builder().id(tastemaker.getId().value()).accountId(tastemaker.getAccountId().value())
                .type(tastemaker.getType()).displayName(tastemaker.getDisplayName()).bio(tastemaker.getBio()).status(tastemaker.getStatus())
                .createdAt(tastemaker.getCreatedAt()).verifiedAt(tastemaker.getVerifiedAt()).updatedAt(tastemaker.getUpdatedAt()).build();
    }

    public Recommendation toDomain(RecommendationEntity entity) {
        return Recommendation.reconstitute(RecommendationId.of(entity.getId()), TastemakerId.of(entity.getTastemakerId()), entity.getTargetType(),
                entity.getTargetId(), entity.getNote(), new SponsorshipInfo(entity.isSponsored(), entity.getSponsorName()), entity.getStatus(),
                entity.isConflictOfInterest(), entity.getCreatedAt(), entity.getPublishedAt(), entity.getRetractedAt(), entity.getUpdatedAt());
    }

    public RecommendationEntity toEntity(Recommendation recommendation) {
        return RecommendationEntity.builder().id(recommendation.getId().value()).tastemakerId(recommendation.getTastemakerId().value())
                .targetType(recommendation.getTargetType()).targetId(recommendation.getTargetId()).note(recommendation.getNote())
                .sponsored(recommendation.getSponsorship().sponsored()).sponsorName(recommendation.getSponsorship().sponsorName())
                .status(recommendation.getStatus()).conflictOfInterest(recommendation.isConflictOfInterest())
                .createdAt(recommendation.getCreatedAt()).publishedAt(recommendation.getPublishedAt())
                .retractedAt(recommendation.getRetractedAt()).updatedAt(recommendation.getUpdatedAt()).build();
    }
}
