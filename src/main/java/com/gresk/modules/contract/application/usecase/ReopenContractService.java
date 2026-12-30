package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.port.in.ReopenContractUseCase;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.valueobject.AuditAction;
import com.gresk.modules.contract.domain.service.ContractHistory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ReopenContractService implements ReopenContractUseCase {

    private final OwnedContracts ownedContracts;
    private final ContractVersions versions;
    private final ContractHistory history;

    @Override
    public Contract execute(UUID contractId, UUID promoterId) {
        Contract reopened = ownedContracts.change(contractId, promoterId, contract -> {
            contract.reopen();
            versions.save(contract, "Enviado, antes de volver a borrador");
        });
        history.record(reopened, AuditAction.REOPENED);
        return reopened;
    }
}
