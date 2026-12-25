package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.valueobject.IndividualNeed;
import com.gresk.modules.logistics.domain.model.valueobject.PersonRef;
import com.gresk.modules.logistics.domain.model.valueobject.PersonType;
import com.gresk.modules.logistics.domain.model.valueobject.TravelPartyMember;
import com.gresk.modules.logistics.domain.model.valueobject.TravelRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record TravelPartyMemberRequest(
        @Schema(description = "El de quien ya estaba, para que siga en sus viajes y en su habitación. Vacío si es alguien nuevo") UUID id,
        @NotNull PersonType personType, @NotNull UUID personId, @NotBlank @Size(max = 255) String displayName, @NotNull TravelRole role,
        @Size(max = 50) List<@NotNull @Valid IndividualNeedRequest> needs, @Valid RoomingPreferenceRequest roomingPreference,
        @Schema(description = "Si no se envía, viaja") Boolean active) {

    public TravelPartyMember toMember() {
        return new TravelPartyMember(id, new PersonRef(personType, personId), displayName, role,
                needs == null ? List.of() : needs.stream().map(need -> new IndividualNeed(need.type(), need.description())).toList(),
                roomingPreference == null ? null : roomingPreference.toPreference(), active == null || active);
    }
}
