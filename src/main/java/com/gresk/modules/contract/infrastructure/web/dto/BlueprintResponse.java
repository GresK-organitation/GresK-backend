package com.gresk.modules.contract.infrastructure.web.dto;

import com.gresk.modules.contract.domain.model.ContractBlueprint;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.valueobject.BlueprintContent;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

public record BlueprintResponse(
        UUID id,
        ContractType type,
        String name,
        @Schema(description = "Es de GresK y no se puede cambiar") boolean system,
        List<BlueprintClauseDto> clauses,
        List<PaymentTermDto> paymentTerms,
        String jurisdiction,
        @Schema(description = "`null` si los contratos llevan la marca de la promotora") LayoutDto layout) {

    public static BlueprintResponse of(ContractBlueprint blueprint) {
        BlueprintContent content = blueprint.getContent();
        return new BlueprintResponse(blueprint.getId().value(), content.type(), content.name(), blueprint.isSystem(),
                content.clauses().stream().map(clause -> new BlueprintClauseDto(clause.title(), clause.content())).toList(),
                content.paymentTerms().stream().map(PaymentTermDto::of).toList(), content.jurisdiction(), LayoutDto.of(content.layout()));
    }
}
