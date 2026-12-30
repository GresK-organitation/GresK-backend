package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.port.in.SendContractUseCase;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractStatus;
import com.gresk.modules.contract.domain.model.valueobject.AuditAction;
import com.gresk.modules.contract.domain.service.ContractHistory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

/** Apunta que un contrato se ha enviado por correo. */
@Component
@RequiredArgsConstructor
class ContractDeliveries {

    private final OwnedContracts ownedContracts;
    private final SendContractUseCase sendContract;
    private final ContractHistory history;

    /** Un borrador pasa a enviado. */
    @Transactional
    public Contract record(UUID contractId, UUID promoterId, String recipient) {
        Contract contract = ownedContracts.find(contractId, promoterId);
        if (contract.getStatus() == ContractStatus.DRAFT) contract = sendContract.execute(contractId, promoterId);
        history.record(contract, AuditAction.SENT_BY_EMAIL, Map.of("to", recipient));
        return contract;
    }
}
