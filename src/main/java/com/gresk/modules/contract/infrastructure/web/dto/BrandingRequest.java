package com.gresk.modules.contract.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BrandingRequest(
        @Schema(description = "`#RRGGBB`. Negro si no se envía", example = "#FF3B00") @Pattern(regexp = "|#[0-9a-fA-F]{6}", message = "usa el formato #RRGGBB") String accentColor,
        @Size(max = 500) String footerText,
        @Schema(description = "`true` para dejar de usar el logo") Boolean removeLogo) {}
