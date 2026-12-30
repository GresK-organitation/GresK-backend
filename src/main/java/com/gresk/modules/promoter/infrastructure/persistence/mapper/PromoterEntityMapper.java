package com.gresk.modules.promoter.infrastructure.persistence.mapper;

import com.gresk.modules.promoter.domain.model.Promoter;
import com.gresk.modules.promoter.infrastructure.persistence.entity.PromoterEntity;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Address;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.City;
import com.gresk.shared.domain.valueobject.Description;
import com.gresk.shared.domain.valueobject.Email;
import com.gresk.shared.domain.valueobject.Name;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class PromoterEntityMapper {

    public Promoter toDomain(PromoterEntity entity) {
        return Promoter.reconstitute(
                PromoterId.of(entity.getId().toString()),
                new AccountId(entity.getAccountId()),
                new AssetId(entity.getLogoAssetId()),
                new Email(entity.getEmail()),
                new Name(entity.getName()),
                new Address(entity.getStreet(), City.of(entity.getCity()), entity.getCountry()),
                new Description(entity.getDescription()),
                entity.getGenres(),
                entity.getCreatedAt(),
                entity.getPhone(),
                entity.getWebsite()
        );
    }

    public PromoterEntity toEntity(Promoter promoter) {
        return PromoterEntity.builder()
                .id(promoter.getId().value())
                .accountId(promoter.getAccountId().value())
                .email(promoter.getEmail().value())
                .name(promoter.getName().value())
                .description(promoter.getDescription().value())
                .logoAssetId(promoter.getLogoAssetId().value())
                .street(promoter.getAddress().street())
                .city(promoter.getAddress().city().value())
                .country(promoter.getAddress().country())
                .phone(promoter.getPhone())
                .website(promoter.getWebsite())
                .createdAt(promoter.getCreatedAt())
                .updatedAt(Instant.now())
                .genres(promoter.getMusicalGenres())
                .build();
    }
}
