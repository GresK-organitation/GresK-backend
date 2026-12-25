package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.port.in.AssignContractUseCase;
import com.gresk.modules.contract.domain.exception.InvalidLinkRequestException;
import com.gresk.modules.contract.domain.model.Contract;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AssignContractService implements AssignContractUseCase {

    private final OwnedContracts ownedContracts;
    private final ContractLinkGuard guard;

    @Override
    public Contract assign(UUID contractId, UUID promoterId, UUID showId, boolean general) {
        if ((showId != null) == general) throw new InvalidLinkRequestException();
        return ownedContracts.change(contractId, promoterId, contract -> contract.assign(
                general ? contract.getLinks().general() : guard.linkToShow(contract.getLinks(), showId, promoterId)));
    }

    @Override
    public Contract unassign(UUID contractId, UUID promoterId) {
        return ownedContracts.change(contractId, promoterId, contract -> contract.assign(contract.getLinks().unassigned()));
    }
}
