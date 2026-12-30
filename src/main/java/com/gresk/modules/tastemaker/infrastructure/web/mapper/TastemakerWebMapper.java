package com.gresk.modules.tastemaker.infrastructure.web.mapper;

import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.SponsorshipInfo;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.infrastructure.web.dto.RecommendationResponse;
import com.gresk.modules.tastemaker.infrastructure.web.dto.TastemakerResponse;
import org.springframework.stereotype.Component;

@Component
public class TastemakerWebMapper {

    public TastemakerResponse toResponse(TastemakerProfile tastemaker) {
        return new TastemakerResponse(tastemaker.getId().value(), tastemaker.getAccountId().value(), tastemaker.getType(),
                tastemaker.getDisplayName(), tastemaker.getBio(), tastemaker.getStatus(), tastemaker.getCreatedAt(), tastemaker.getVerifiedAt());
    }

    public RecommendationResponse toResponse(Recommendation recommendation) {
        SponsorshipInfo sponsorship = recommendation.getSponsorship();
        return new RecommendationResponse(recommendation.getId().value(), recommendation.getTastemakerId().value(),
                recommendation.getTargetType(), recommendation.getTargetId(), recommendation.getNote(), sponsorship.sponsored(),
                sponsorship.sponsorName(), recommendation.getStatus(), recommendation.isConflictOfInterest(), recommendation.getPublishedAt());
    }
}
