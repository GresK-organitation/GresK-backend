package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.port.in.ArchiveContractUseCase;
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
public class ArchiveContractService implements ArchiveContractUseCase {

    private final OwnedContracts ownedContracts;
    private final ContractHistory history;

    @Override
    public Contract execute(UUID contractId, UUID promoterId) {
        Contract archived = ownedContracts.change(contractId, promoterId, Contract::archive);
        history.record(archived, AuditAction.ARCHIVED);
        return archived;
    }
}
