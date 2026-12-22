package com.gresk.modules.venue.infrastructure.persistence.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.gresk.modules.venue.domain.model.PromoterVenueProfile;
import com.gresk.modules.venue.domain.model.PromoterVenueProfileId;
import com.gresk.modules.venue.infrastructure.persistence.entity.PromoterVenueProfileEntity;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.VenueId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PromoterVenueProfileEntityMapper {

    private final JsonColumns json;

    public PromoterVenueProfile toDomain(PromoterVenueProfileEntity e) {
        return PromoterVenueProfile.reconstitute(
                new PromoterVenueProfileId(e.getId()), PromoterId.of(e.getPromoterId()), new VenueId(e.getVenueId()),
                e.getCreatedAt(), e.getContactName(), e.getContactPhone(), e.getContactEmail(), e.getInternalNotes(),
                json.read(e.getTagsJson(), new TypeReference<List<String>>() {}), e.getUpdatedAt()
        );
    }

    public PromoterVenueProfileEntity toEntity(PromoterVenueProfile p) {
        return PromoterVenueProfileEntity.builder()
                .id(p.getId().value())
                .promoterId(p.getPromoterId().value())
                .venueId(p.getVenueId().value())
                .contactName(p.getContactName())
                .contactPhone(p.getContactPhone())
                .contactEmail(p.getContactEmail())
                .internalNotes(p.getInternalNotes())
                .tagsJson(json.write(p.getTags()))
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }
}
