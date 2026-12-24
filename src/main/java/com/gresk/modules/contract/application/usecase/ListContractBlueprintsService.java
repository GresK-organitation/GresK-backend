package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.port.in.ListContractBlueprintsUseCase;
import com.gresk.modules.contract.domain.model.ContractBlueprint;
import com.gresk.modules.contract.domain.port.out.ContractBlueprintRepository;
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
public class ListContractBlueprintsService implements ListContractBlueprintsUseCase {

    private final ContractBlueprintRepository blueprints;

    @Override
    public PageResult<ContractBlueprint> execute(UUID promoterId, PageQuery page) {
        return blueprints.findPage(PromoterId.of(promoterId), page);
    }
}
