package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.port.in.ListContractsUseCase;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractStatus;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.port.out.ContractRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListContractsService implements ListContractsUseCase {

    private final ContractRepository contracts;

    @Override
    public PageResult<Contract> execute(UUID promoterId, ContractStatus status, ContractType type, PageQuery page) {
        return contracts.findPage(PromoterId.of(promoterId), status, type, page);
    }
}
