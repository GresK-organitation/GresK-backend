package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.valueobject.CrewProfile;
import com.gresk.shared.domain.valueobject.Name;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCrewMemberRequest(@NotBlank @Size(min = 2, max = 100) String name, @NotBlank @Size(max = 100) String defaultRole,
                                      @Size(max = 50) String contactPhone, @Size(max = 255) String contactEmail) {

    public CrewProfile profile() {
        return new CrewProfile(Name.of(name), defaultRole, contactPhone, contactEmail);
    }
}
