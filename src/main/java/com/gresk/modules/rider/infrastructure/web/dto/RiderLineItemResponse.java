package com.gresk.modules.rider.infrastructure.web.dto;

import com.gresk.modules.rider.api.FulfillmentSource;
import com.gresk.modules.rider.api.RiderItemCategory;
import com.gresk.modules.rider.domain.model.valueobject.EquipmentEquivalence;
import com.gresk.modules.rider.domain.model.valueobject.SubstitutionStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record RiderLineItemResponse(
        UUID id,
        RiderItemCategory category,
        String description,
        int quantity,
        boolean required,
        Map<String, String> attributes,
        FulfillmentSource fulfillmentSource,
        @Schema(description = "`null` si no se ha propuesto ninguna alternativa") EquivalenceResponse equivalence,
        String notes) {

    public record EquivalenceResponse(String requestedSpec, String proposedAlternative, SubstitutionStatus status,
                                      EquipmentEquivalence.ProposedBy proposedBy, String notes, Instant proposedAt, Instant decidedAt) {}
}
