package com.gresk.modules.venue.infrastructure.persistence.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.modules.venue.domain.model.PromoterVenueProfile;
import com.gresk.modules.venue.domain.model.PromoterVenueProfileId;
import com.gresk.modules.venue.domain.model.VenueId;
import com.gresk.modules.venue.infrastructure.persistence.entity.PromoterVenueProfileEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PromoterVenueProfileMapper {

    private final ObjectMapper objectMapper;

    public PromoterVenueProfile toDomain(PromoterVenueProfileEntity e) {
        return PromoterVenueProfile.reconstitute(
                new PromoterVenueProfileId(e.getId()), PromoterId.of(e.getPromoterId()), new VenueId(e.getVenueId()),
                e.getCreatedAt(), e.getContactName(), e.getContactPhone(), e.getContactEmail(), e.getInternalNotes(),
                deserializeTags(e.getTagsJson()), e.getUpdatedAt()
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
                .tagsJson(serializeTags(p.getTags()))
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }

    private String serializeTags(List<String> tags) {
        try {
            return objectMapper.writeValueAsString(tags);
        } catch (JsonProcessingException e) {
            return "[]";
        }
    }

    private List<String> deserializeTags(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (JsonProcessingException e) {
            return List.of();
        }
    }
}
