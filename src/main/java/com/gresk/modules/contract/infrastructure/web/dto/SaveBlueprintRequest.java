package com.gresk.modules.contract.infrastructure.web.dto;

import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.valueobject.BlueprintClause;
import com.gresk.modules.contract.domain.model.valueobject.BlueprintContent;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record SaveBlueprintRequest(
        @NotNull ContractType type,
        @Schema(example = "Sala pequeña") @NotBlank @Size(max = 160) String name,
        @Size(max = 200) List<@NotNull @Valid BlueprintClauseDto> clauses,
        @Size(max = 100) List<@NotNull @Valid PaymentTermDto> paymentTerms,
        @Size(max = 160) String jurisdiction,
        @Schema(description = "Si no se envía, los contratos llevan la marca de la promotora") @Valid LayoutDto layout) {

    public BlueprintContent toContent() {
        return new BlueprintContent(type, name,
                clauses == null ? List.of() : clauses.stream().map(clause -> new BlueprintClause(clause.title(), clause.content())).toList(),
                paymentTerms == null ? List.of() : paymentTerms.stream().map(PaymentTermDto::toPaymentTerm).toList(),
                jurisdiction, layout == null ? null : layout.toLayout());
    }
}
