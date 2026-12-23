package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.TourStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChangeTourStatusRequest(
        @Schema(example = "ACTIVE") @NotNull TourStatus targetStatus,
        @Schema(description = "Solo al cancelar: se añade a las notas") @Size(max = 1000) String reason) {}
