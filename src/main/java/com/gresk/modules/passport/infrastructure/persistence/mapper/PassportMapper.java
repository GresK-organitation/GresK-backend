package com.gresk.modules.passport.infrastructure.persistence.mapper;

import com.gresk.modules.passport.domain.model.DigitalPassport;
import com.gresk.modules.passport.domain.model.valueobject.LoyaltyLevel;
import com.gresk.modules.passport.infrastructure.persistence.entity.DigitalPassportEntity;
import org.springframework.stereotype.Component;

@Component
public class PassportMapper {

    public DigitalPassport toDomain(DigitalPassportEntity e) {
        return DigitalPassport.reconstitute(e.getUserId(), LoyaltyLevel.valueOf(e.getCurrentLevel()), e.getCreatedAt());
    }

    public DigitalPassportEntity toEntity(DigitalPassport passport) {
        return DigitalPassportEntity.builder()
                .userId(passport.getUserId())
                .currentLevel(passport.getCurrentLevel().name())
                .createdAt(passport.getCreatedAt())
                .build();
    }
}
