package com.gresk.modules.rider.infrastructure.web.dto;

import com.gresk.modules.rider.api.RiderItemCategory;
import com.gresk.modules.rider.domain.model.RiderStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Lo que ve quien abre el enlace: solo lo que necesita para preparar el concierto, sin ids de cuentas ni datos internos. */
public record PublicRiderResponse(
        String name,
        RiderStatus status,
        Integer soundCheckDurationMinutes,
        String soundCheckNotes,
        @Schema(description = "`null` si no se ha indicado ninguna") StageDimensionsResponse stageDimensions,
        List<StageElementResponse> stageElements,
        List<StaffMemberResponse> staff,
        List<PublicLineItemResponse> lineItems,
        String additionalNotes,
        String hospitalityNotes,
        Instant updatedAt) {

    public record PublicLineItemResponse(
            UUID id,
            RiderItemCategory category,
            String description,
            int quantity,
            boolean required,
            Map<String, String> attributes,
            @Schema(description = "Alternativa aprobada; `null` si no hay") String approvedAlternative,
            String notes) {}
}
