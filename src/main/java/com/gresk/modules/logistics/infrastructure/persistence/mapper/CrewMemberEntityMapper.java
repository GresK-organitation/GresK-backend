package com.gresk.modules.logistics.infrastructure.persistence.mapper;

import com.gresk.modules.logistics.domain.model.CrewMember;
import com.gresk.modules.logistics.domain.model.CrewMemberId;
import com.gresk.modules.logistics.domain.model.valueobject.CrewProfile;
import com.gresk.modules.logistics.infrastructure.persistence.entity.CrewMemberDocumentEmbeddable;
import com.gresk.modules.logistics.infrastructure.persistence.entity.CrewMemberEntity;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.IdentityDocument;
import com.gresk.shared.domain.valueobject.Name;
import org.springframework.stereotype.Component;

@Component
public class CrewMemberEntityMapper {

    public CrewMember toDomain(CrewMemberEntity entity) {
        return CrewMember.reconstitute(new CrewMemberId(entity.getId()), PromoterId.of(entity.getPromoterId()),
                new CrewProfile(Name.reconstitute(entity.getName()), entity.getDefaultRole(), entity.getContactPhone(), entity.getContactEmail()),
                entity.getDocuments().stream().map(document -> new IdentityDocument(document.getType(), document.getDocumentNumber(),
                        document.getIssuingCountry(), document.getExpiryDate())).toList(),
                entity.isActive(), entity.getCreatedAt(), entity.getUpdatedAt());
    }

    public CrewMemberEntity toEntity(CrewMember crewMember) {
        CrewProfile profile = crewMember.getProfile();
        CrewMemberEntity entity = CrewMemberEntity.builder()
                .id(crewMember.getId().value()).promoterId(crewMember.getPromoterId().value())
                .name(profile.name().value()).defaultRole(profile.defaultRole())
                .contactPhone(profile.contactPhone()).contactEmail(profile.contactEmail()).active(crewMember.isActive())
                .createdAt(crewMember.getCreatedAt()).updatedAt(crewMember.getUpdatedAt())
                .build();
        for (IdentityDocument document : crewMember.getDocuments()) {
            entity.getDocuments().add(new CrewMemberDocumentEmbeddable(document.type(), document.documentNumber(), document.issuingCountry(),
                    document.expiryDate()));
        }
        return entity;
    }
}
