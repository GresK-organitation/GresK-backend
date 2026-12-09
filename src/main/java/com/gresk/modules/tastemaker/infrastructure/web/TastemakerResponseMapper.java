package com.gresk.modules.tastemaker.infrastructure.web;

import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import org.springframework.stereotype.Component;

@Component
public class TastemakerResponseMapper {

    public TastemakerResponse toResponse(TastemakerProfile profile) {
        return new TastemakerResponse(
                profile.getId().toString(),
                profile.getAccountId().toString(),
                profile.getType().name(),
                profile.getDisplayName(),
                profile.getBio(),
                profile.getStatus().name(),
                profile.getCreatedAt().toString(),
                profile.getVerifiedAt() != null ? profile.getVerifiedAt().toString() : null
        );
    }
}
