package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.port.in.CloneContractUseCase;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.valueobject.AuditAction;
import com.gresk.modules.contract.domain.port.out.ContractRepository;
import com.gresk.modules.contract.domain.service.ContractHistory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CloneContractService implements CloneContractUseCase {

    private final OwnedContracts ownedContracts;
    private final ContractRepository contracts;
    private final ContractNumbers numbers;
    private final ContractHistory history;

    @Override
    public Contract execute(UUID contractId, UUID promoterId) {
        Contract original = ownedContracts.find(contractId, promoterId);
        Contract copy = contracts.save(original.copy(numbers.next(original.getPromoterId())));
        history.record(copy, AuditAction.CLONED, Map.of("from", original.getReferenceNumber()));
        return copy;
    }
}
