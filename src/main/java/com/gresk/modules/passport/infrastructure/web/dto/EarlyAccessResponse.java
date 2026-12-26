package com.gresk.modules.passport.infrastructure.web.dto;

import com.gresk.modules.passport.application.dto.EarlyAccessDetails;
import com.gresk.modules.passport.domain.model.LoyaltyLevel;
import io.swagger.v3.oas.annotations.media.Schema;

public record EarlyAccessResponse(
        @Schema(description = "Mientras es `true`, solo compra quien lo ha canjeado") boolean enabled,
        @Schema(description = "Nivel desde el que se puede canjear; null si nunca se ha configurado", example = "GOLD") LoyaltyLevel minLevel,
        @Schema(description = "Cuántas personas lo pueden canjear", example = "50") int quota,
        @Schema(description = "Canjes que quedan", example = "12") int remaining,
        @Schema(description = "Ya lo he canjeado; `false` sin sesión") boolean redeemed) {

    public static final EarlyAccessResponse NONE = new EarlyAccessResponse(false, null, 0, 0, false);

    public static EarlyAccessResponse of(EarlyAccessDetails details) {
        return new EarlyAccessResponse(details.config().enabled(), details.config().minLevel(), details.config().quota(),
                details.remaining(), details.redeemed());
    }
}
