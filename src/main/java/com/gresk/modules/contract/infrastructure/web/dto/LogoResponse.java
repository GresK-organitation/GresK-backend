package com.gresk.modules.contract.infrastructure.web.dto;

import com.gresk.modules.contract.domain.model.valueobject.Logo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Base64;

public record LogoResponse(@Schema(description = "La imagen incrustada", example = "data:image/png;base64,iVBORw0KGgo=") String dataUrl) {

    public static LogoResponse of(Logo logo) {
        return new LogoResponse("data:" + logo.contentType() + ";base64," + Base64.getEncoder().encodeToString(logo.content()));
    }
}
