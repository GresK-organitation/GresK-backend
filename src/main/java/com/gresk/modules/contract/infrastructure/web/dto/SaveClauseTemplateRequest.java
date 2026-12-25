package com.gresk.modules.contract.infrastructure.web.dto;

import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.valueobject.ClauseCategory;
import com.gresk.modules.contract.domain.model.valueobject.ClauseContent;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record SaveClauseTemplateRequest(
        @NotNull ClauseCategory category,
        @Schema(example = "Cancelación por lluvia") @NotBlank @Size(max = 255) String title,
        @Schema(description = "Admite datos entre corchetes, como `[Recinto]`") @NotBlank @Size(max = 50_000) String contentTemplate,
        @Schema(description = "En qué contratos se ofrece") @NotEmpty List<@NotNull ContractType> applicableTypes,
        @Schema(description = "País al que se aplica. `ANY` si no se envía", example = "ES") @Size(max = 10) String jurisdictionScope) {

    public ClauseContent toContent() {
        return new ClauseContent(category, title, contentTemplate, applicableTypes, jurisdictionScope);
    }
}
