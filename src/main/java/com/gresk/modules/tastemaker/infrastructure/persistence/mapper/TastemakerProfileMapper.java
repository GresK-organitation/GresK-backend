package com.gresk.modules.tastemaker.infrastructure.persistence.mapper;

import com.gresk.modules.account.domain.model.AccountId;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.infrastructure.persistence.entity.TastemakerProfileEntity;
import org.springframework.stereotype.Component;

@Component
public class TastemakerProfileMapper {

    public TastemakerProfile toDomain(TastemakerProfileEntity e) {
        return TastemakerProfile.reconstitute(
                TastemakerId.of(e.getId()),
                AccountId.of(e.getAccountId()),
                e.getType(),
                e.getDisplayName(),
                e.getBio(),
                e.getStatus(),
                e.getCreatedAt(),
                e.getVerifiedAt(),
                e.getUpdatedAt()
        );
    }

    public TastemakerProfileEntity toEntity(TastemakerProfile profile) {
        return TastemakerProfileEntity.builder()
                .id(profile.getId().value())
                .accountId(profile.getAccountId().value())
                .type(profile.getType())
                .displayName(profile.getDisplayName())
                .bio(profile.getBio())
                .status(profile.getStatus())
                .createdAt(profile.getCreatedAt())
                .verifiedAt(profile.getVerifiedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }
}
