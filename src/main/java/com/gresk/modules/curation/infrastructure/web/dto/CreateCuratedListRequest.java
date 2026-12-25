package com.gresk.modules.curation.infrastructure.web.dto;

import com.gresk.modules.curation.domain.model.ListVisibility;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCuratedListRequest(@Schema(example = "Salas pequeñas de Barcelona") @NotBlank @Size(max = 120) String title,
                                       @Schema(example = "Donde empezó todo") @Size(max = 500) String description,
                                       @Schema(description = "Si falta, privada") ListVisibility visibility) {}
