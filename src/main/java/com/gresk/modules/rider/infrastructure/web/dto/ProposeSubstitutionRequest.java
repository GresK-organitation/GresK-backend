package com.gresk.modules.rider.infrastructure.web.dto;

import com.gresk.modules.rider.domain.model.valueobject.EquipmentEquivalence;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProposeSubstitutionRequest(
        @Schema(example = "Vox AC30") @NotBlank @Size(max = 255) String proposedAlternative,
        @NotNull EquipmentEquivalence.ProposedBy proposedBy,
        @Size(max = 2000) String notes) {}
