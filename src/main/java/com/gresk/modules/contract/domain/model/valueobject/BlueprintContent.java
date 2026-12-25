package com.gresk.modules.contract.domain.model.valueobject;

import com.gresk.modules.contract.domain.model.ContractType;

import java.util.List;

/**
 * Con qué empieza un contrato hecho desde una plantilla.
 *
 * @param layout {@code null} para usar la marca de la promotora
 */
public record BlueprintContent(ContractType type, String name, List<BlueprintClause> clauses, List<PaymentTerm> paymentTerms,
                               String jurisdiction, ContractLayout layout) {

    public BlueprintContent {
        name = name.trim();
        clauses = clauses == null ? List.of() : List.copyOf(clauses);
        paymentTerms = paymentTerms == null ? List.of() : List.copyOf(paymentTerms);
        jurisdiction = jurisdiction == null || jurisdiction.isBlank() ? null : jurisdiction.trim();
    }
}
