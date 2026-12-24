package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.port.in.SignContractUseCase;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.valueobject.AuditAction;
import com.gresk.modules.contract.domain.port.out.ContractRepository;
import com.gresk.modules.contract.domain.service.ContractHistory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** Deja apuntado en el contrato dónde está su PDF firmado. */
@Component
@RequiredArgsConstructor
class SignedPdfAttacher {

    private final OwnedContracts ownedContracts;
    private final ContractRepository contracts;
    private final SignContractUseCase signContract;
    private final ContractHistory history;

    /** @param replacedKey dónde está el PDF anterior, que ya sobra; {@code null} si no había */
    record Attached(Contract contract, String replacedKey) {}

    /** Si se esperaba la firma, el contrato queda firmado en la misma transacción. */
    @Transactional
    public Attached attach(UUID contractId, UUID promoterId, String key) {
        Contract contract = ownedContracts.find(contractId, promoterId);
        if (contract.getStatus().isPendingSignature()) contract = signContract.execute(contractId, promoterId);
        String previous = contract.hasSignedPdf() ? contract.getSignedPdfKey() : null;
        contract.attachSignedPdf(key);
        Contract saved = contracts.save(contract);
        history.record(saved, AuditAction.SIGNED_PDF_UPLOADED);
        return new Attached(saved, previous);
    }
}
