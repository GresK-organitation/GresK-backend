package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.port.in.ListCounterpartiesUseCase;
import com.gresk.modules.contract.domain.model.valueobject.Counterparty;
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
public class ListCounterpartiesService implements ListCounterpartiesUseCase {

    private final ContractRepository contracts;

    @Override
    public PageResult<Counterparty> execute(UUID promoterId, PageQuery page) {
        return contracts.findCounterparties(PromoterId.of(promoterId), page);
    }
}
