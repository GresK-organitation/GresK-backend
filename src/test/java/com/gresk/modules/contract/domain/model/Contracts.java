package com.gresk.modules.contract.domain.model;

import com.gresk.modules.contract.domain.model.valueobject.CompanyBranding;
import com.gresk.modules.contract.domain.model.valueobject.ContractClause;
import com.gresk.modules.contract.domain.model.valueobject.ContractLayout;
import com.gresk.modules.contract.domain.model.valueobject.ContractLinks;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import com.gresk.modules.contract.domain.model.valueobject.ContractTerms;
import com.gresk.modules.contract.domain.model.valueobject.FinancialTerms;
import com.gresk.modules.contract.domain.model.valueobject.PaymentTerm;
import com.gresk.modules.contract.domain.model.valueobject.PerformanceDetails;
import com.gresk.modules.contract.domain.model.valueobject.WithholdingTax;
import com.gresk.modules.contract.domain.model.valueobject.WithholdingTaxType;
import com.gresk.shared.domain.id.PromoterId;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Contratos de ejemplo para los tests. */
public final class Contracts {

    public static final ContractParty PROMOTER = new ContractParty("Mi Promotora SL", "B1", "Calle 1", "Ana", "Gerente", "ana@example.com", "ES", true);
    public static final ContractParty AGENCY = new ContractParty("Agencia Sur", "X9", null, null, null, "sur@example.com", "FR", false);

    private Contracts() {}

    /** Con todo relleno: 1.500,50 €, dos pagos, retención y dos cláusulas. */
    public static ContractTerms terms() {
        return new ContractTerms(PROMOTER, AGENCY, new PerformanceDetails("Sala Apolo", LocalDate.of(2027, 5, 1), 90, "21:30"),
                new FinancialTerms(new BigDecimal("1500.50"), "EUR",
                        List.of(new PaymentTerm(new BigDecimal("40"), "Anticipo", "Transferencia", false), new PaymentTerm(null, null, null, false)),
                        new WithholdingTax(WithholdingTaxType.IRNR_NON_RESIDENT, new BigDecimal("19.00"), new BigDecimal("1500.50"), new BigDecimal("285.10"), null)),
                List.of(new ContractClause(1, "Objeto", "[Artista] actúa en [Recinto]."), new ContractClause(2, "Pago", "Según calendario")),
                "Barcelona", "Girona", LocalDate.of(2027, 1, 10));
    }

    public static ContractTerms empty() {
        return ContractTerms.startingWith(null, null);
    }

    public static ContractLayout layout() {
        return ContractLayout.branded(CompanyBranding.none());
    }

    public static Contract draft(UUID promoterId) {
        return draft(promoterId, terms(), ContractLinks.none());
    }

    public static Contract draft(UUID promoterId, ContractTerms terms, ContractLinks links) {
        return Contract.create(PromoterId.of(promoterId), ContractType.PERFORMANCE, "GRK-2026-001", terms, layout(), links);
    }

    public static Contract sent(UUID promoterId) {
        Contract contract = draft(promoterId);
        contract.send();
        return contract;
    }

    public static Contract signed(UUID promoterId) {
        Contract contract = sent(promoterId);
        contract.sign();
        return contract;
    }

    /** En un estado cualquiera, haya o no una forma de llegar hasta él. */
    public static Contract in(ContractStatus status) {
        Contract draft = draft(UUID.randomUUID());
        return Contract.reconstitute(draft.getId(), draft.getPromoterId(), draft.getType(), draft.getReferenceNumber(), status, draft.getTerms(),
                draft.getLayout(), draft.getLinks(), null, null, 1, Instant.EPOCH, Instant.EPOCH);
    }
}
