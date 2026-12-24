package com.gresk.modules.contract.infrastructure.web.dto;

import com.gresk.modules.contract.domain.model.valueobject.ContractLayout;
import com.gresk.modules.contract.domain.model.valueobject.LogoPosition;
import com.gresk.modules.contract.domain.model.valueobject.LogoSize;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/** Cómo se ve un contrato. */
public record LayoutDto(
        @Schema(description = "`null` para «Contrato de …» según el tipo") @Size(max = 160) String title,
        @Size(max = 2000) String intro,
        @Size(max = 500) String footer,
        UUID logoId,
        @Schema(description = "A la izquierda si no se envía") LogoPosition logoPosition,
        @Schema(description = "Mediano si no se envía") LogoSize logoSize,
        @Schema(description = "`#RRGGBB`. Negro si no se envía", example = "#FF3B00") @Pattern(regexp = "|#[0-9a-fA-F]{6}", message = "usa el formato #RRGGBB") String accentColor,
        boolean pageNumbers) {

    /** {@code null} en los contratos anteriores a que se pudiera elegir. */
    public static LayoutDto of(ContractLayout layout) {
        return layout == null ? null : new LayoutDto(layout.title(), layout.intro(), layout.footer(), layout.logoId(), layout.logoPosition(),
                layout.logoSize(), layout.accentColor(), layout.pageNumbers());
    }

    public ContractLayout toLayout() {
        return new ContractLayout(title, intro, footer, logoId, logoPosition, logoSize, accentColor, pageNumbers);
    }
}
