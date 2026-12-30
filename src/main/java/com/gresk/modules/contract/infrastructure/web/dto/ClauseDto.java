package com.gresk.modules.contract.infrastructure.web.dto;

import com.gresk.modules.contract.domain.model.valueobject.ContractClause;
import jakarta.validation.constraints.Size;

public record ClauseDto(int order, @Size(max = 255) String title, @Size(max = 50_000) String content) {

    public ContractClause toClause() {
        return new ContractClause(order, title, content);
    }
}
