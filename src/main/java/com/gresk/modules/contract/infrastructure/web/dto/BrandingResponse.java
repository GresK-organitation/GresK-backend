package com.gresk.modules.contract.infrastructure.web.dto;

import com.gresk.modules.contract.application.dto.BrandingWithLogo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

public record BrandingResponse(UUID logoId, String accentColor, String footerText,
                               @Schema(description = "El logo incrustado, o `null` si no hay") String logoDataUrl) {

    public static BrandingResponse of(BrandingWithLogo found) {
        return new BrandingResponse(found.branding().logoId(), found.branding().accentColor(), found.branding().footerText(),
                found.logo() == null ? null : LogoResponse.of(found.logo()).dataUrl());
    }
}
