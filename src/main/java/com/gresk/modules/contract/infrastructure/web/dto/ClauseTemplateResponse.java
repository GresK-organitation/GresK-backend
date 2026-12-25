package com.gresk.modules.contract.infrastructure.web.dto;

import com.gresk.modules.contract.domain.model.ClauseTemplate;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.valueobject.ClauseCategory;
import com.gresk.modules.contract.domain.model.valueobject.ClauseContent;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

public record ClauseTemplateResponse(
        UUID id,
        String code,
        ClauseCategory category,
        String title,
        String contentTemplate,
        List<ContractType> applicableTypes,
        @Schema(description = "País al que se aplica, o `ANY`") String jurisdictionScope,
        @Schema(description = "Es de GresK y no se puede cambiar") boolean systemDefault,
        @Schema(description = "Sube cada vez que se cambia") int version,
        boolean active) {

    public static ClauseTemplateResponse of(ClauseTemplate template) {
        ClauseContent content = template.getContent();
        return new ClauseTemplateResponse(template.getId().value(), template.getCode(), content.category(), content.title(), content.text(),
                content.applicableTypes(), content.jurisdictionScope(), template.isSystem(), template.getRevision(), template.isActive());
    }
}
