package com.gresk.modules.logistics.infrastructure.web.mapper;

import com.gresk.modules.logistics.domain.model.CrewMember;
import com.gresk.modules.logistics.domain.model.valueobject.CrewProfile;
import com.gresk.modules.logistics.infrastructure.web.dto.CrewMemberResponse;
import org.springframework.stereotype.Component;

@Component
public class CrewMemberWebMapper {

    public CrewMemberResponse toResponse(CrewMember crewMember) {
        CrewProfile profile = crewMember.getProfile();
        return new CrewMemberResponse(crewMember.getId().value(), crewMember.getPromoterId().value(), profile.name().value(),
                profile.defaultRole(), profile.contactPhone(), profile.contactEmail(),
                crewMember.getDocuments().stream().map(document -> new CrewMemberResponse.Document(document.type(), document.documentNumber(),
                        document.issuingCountry(), document.expiryDate())).toList(),
                crewMember.isActive(), crewMember.getCreatedAt(), crewMember.getUpdatedAt());
    }
}
