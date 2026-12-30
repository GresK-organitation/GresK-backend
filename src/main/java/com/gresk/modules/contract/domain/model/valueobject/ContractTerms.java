package com.gresk.modules.contract.domain.model.valueobject;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Lo que dice un contrato. En un borrador puede faltar todo: lo que no se ha rellenado es {@code null}.
 *
 * @param partyA la promotora
 * @param partyB la otra parte
 */
public record ContractTerms(ContractParty partyA, ContractParty partyB, PerformanceDetails performance, FinancialTerms financial,
                            List<ContractClause> clauses, String jurisdiction, String city, LocalDate date) {

    public ContractTerms {
        partyA = partyA == null ? null : partyA.orNull();
        partyB = partyB == null ? null : partyB.orNull();
        performance = performance == null ? null : performance.orNull();
        financial = financial == null ? null : financial.orNull();
        clauses = clauses == null ? List.of() : List.copyOf(clauses);
        jurisdiction = Texts.blankToNull(jurisdiction);
        city = Texts.blankToNull(city);
    }

    /** Un contrato en blanco, solo con los datos de la promotora. */
    public static ContractTerms startingWith(ContractParty partyA, List<ContractClause> clauses) {
        return new ContractTerms(partyA, null, null, null, clauses, null, null, null);
    }

    /** {@code null} si no se sabe. */
    public String counterpartyName() {
        return partyB == null ? null : partyB.name();
    }

    /** {@code null} si no se ha indicado. */
    public BigDecimal feeAmount() {
        return financial == null ? null : financial.feeAmount();
    }
}
