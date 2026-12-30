package com.gresk.modules.rider.infrastructure.web.dto;

import com.gresk.modules.rider.domain.model.RiderStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RiderResponse(
        UUID id,
        UUID artistId,
        UUID promoterId,
        String name,
        RiderStatus status,
        @Schema(description = "`null` si no se ha compartido") String shareToken,
        Integer soundCheckDurationMinutes,
        String soundCheckNotes,
        @Schema(description = "`null` si no se ha indicado ninguna") StageDimensionsResponse stageDimensions,
        List<StageElementResponse> stageElements,
        List<StaffMemberResponse> staff,
        List<RiderLineItemResponse> lineItems,
        String additionalNotes,
        String hospitalityNotes,
        boolean archived,
        Instant createdAt,
        Instant updatedAt) {}
