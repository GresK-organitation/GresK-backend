package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.port.in.ListContractVersionsUseCase;
import com.gresk.modules.contract.domain.model.ContractVersion;
import com.gresk.modules.contract.domain.port.out.ContractVersionRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListContractVersionsService implements ListContractVersionsUseCase {

    private final OwnedContracts ownedContracts;
    private final ContractVersionRepository versions;

    @Override
    public PageResult<ContractVersion> execute(UUID contractId, UUID promoterId, PageQuery page) {
        return versions.findPage(ownedContracts.find(contractId, promoterId).getId(), page);
    }
}
