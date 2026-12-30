package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.valueobject.CrewProfile;
import com.gresk.shared.domain.valueobject.IdentityDocument;
import com.gresk.shared.domain.valueobject.Name;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateCrewMemberRequest(@NotBlank @Size(min = 2, max = 100) String name, @NotBlank @Size(max = 100) String defaultRole,
                                      @Size(max = 50) String contactPhone, @Size(max = 255) String contactEmail,
                                      @Size(max = 20) List<@NotNull @Valid CrewDocumentRequest> documents) {

    public CrewProfile profile() {
        return new CrewProfile(Name.of(name), defaultRole, contactPhone, contactEmail);
    }

    public List<IdentityDocument> toDocuments() {
        return documents == null ? List.of() : documents.stream().map(CrewDocumentRequest::toDocument).toList();
    }
}
