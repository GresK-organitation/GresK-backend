package com.gresk.modules.contract.domain.model.valueobject;

import com.gresk.modules.contract.domain.model.ContractType;

import java.util.List;

/**
 * Lo que dice una cláusula del catálogo y dónde se ofrece.
 *
 * @param jurisdictionScope país al que se aplica, o {@code ANY}
 */
public record ClauseContent(ClauseCategory category, String title, String text, List<ContractType> applicableTypes,
                            String jurisdictionScope) {

    private static final String ANYWHERE = "ANY";

    public ClauseContent {
        applicableTypes = applicableTypes == null ? List.of() : List.copyOf(applicableTypes);
        jurisdictionScope = jurisdictionScope == null || jurisdictionScope.isBlank() ? ANYWHERE : jurisdictionScope.trim();
    }
}
