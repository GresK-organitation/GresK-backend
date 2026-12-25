package com.gresk.modules.contract.domain.model;

import com.gresk.modules.contract.domain.model.valueobject.ContractTerms;
import com.gresk.shared.domain.id.ContractId;
import lombok.Getter;

import java.time.Instant;

/** Cómo estaba un contrato en un momento de la negociación. Su contenido no cambia nunca; solo deja de ser la última. */
@Getter
public final class ContractVersion {

    private final ContractVersionId id;
    private final ContractId contractId;
    private final int versionNumber;
    private final ContractTerms terms;
    private final String changeSummary;
    private final String createdBy;
    private final Instant createdAt;
    private ContractVersionStatus status;

    private ContractVersion(ContractVersionId id, ContractId contractId, int versionNumber, ContractTerms terms, String changeSummary,
                            String createdBy, Instant createdAt, ContractVersionStatus status) {
        this.id = id;
        this.contractId = contractId;
        this.versionNumber = versionNumber;
        this.terms = terms;
        this.changeSummary = changeSummary;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.status = status;
    }

    static ContractVersion of(ContractId contractId, int versionNumber, ContractTerms terms, String changeSummary, String createdBy) {
        return new ContractVersion(ContractVersionId.generate(), contractId, versionNumber, terms, changeSummary, createdBy,
                Instant.now(), ContractVersionStatus.CURRENT);
    }

    public static ContractVersion reconstitute(ContractVersionId id, ContractId contractId, int versionNumber, ContractTerms terms,
                                               String changeSummary, String createdBy, Instant createdAt, ContractVersionStatus status) {
        return new ContractVersion(id, contractId, versionNumber, terms, changeSummary, createdBy, createdAt, status);
    }

    public void supersede() {
        this.status = ContractVersionStatus.SUPERSEDED;
    }
}
