package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.port.in.GetContractBlueprintUseCase;
import com.gresk.modules.contract.domain.exception.ContractBlueprintNotFoundException;
import com.gresk.modules.contract.domain.model.BlueprintId;
import com.gresk.modules.contract.domain.model.ContractBlueprint;
import com.gresk.modules.contract.domain.port.out.ContractBlueprintRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetContractBlueprintService implements GetContractBlueprintUseCase {

    private final ContractBlueprintRepository blueprints;

    @Override
    public ContractBlueprint execute(UUID blueprintId, UUID promoterId) {
        return blueprints.findVisible(new BlueprintId(blueprintId), PromoterId.of(promoterId))
                .orElseThrow(() -> new ContractBlueprintNotFoundException(blueprintId));
    }
}
