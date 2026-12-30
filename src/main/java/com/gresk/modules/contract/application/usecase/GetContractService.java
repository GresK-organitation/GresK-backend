package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.port.in.GetContractUseCase;
import com.gresk.modules.contract.domain.model.Contract;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetContractService implements GetContractUseCase {

    private final OwnedContracts ownedContracts;

    @Override
    public Contract execute(UUID contractId, UUID promoterId) {
        return ownedContracts.find(contractId, promoterId);
    }
}
