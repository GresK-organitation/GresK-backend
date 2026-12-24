package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.port.in.GetContractBlueprintUseCase;
import com.gresk.modules.contract.application.port.in.SaveContractBlueprintUseCase;
import com.gresk.modules.contract.domain.model.ContractBlueprint;
import com.gresk.modules.contract.domain.model.valueobject.BlueprintContent;
import com.gresk.modules.contract.domain.port.out.ContractBlueprintRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SaveContractBlueprintService implements SaveContractBlueprintUseCase {

    private final GetContractBlueprintUseCase getBlueprint;
    private final ContractBlueprintRepository blueprints;
    private final ContractLinkGuard guard;

    @Override
    public ContractBlueprint create(UUID promoterId, BlueprintContent content) {
        guard.requireOwnLogo(content.layout(), promoterId);
        return blueprints.save(ContractBlueprint.create(PromoterId.of(promoterId), content));
    }

    @Override
    public ContractBlueprint update(UUID blueprintId, UUID promoterId, BlueprintContent content) {
        ContractBlueprint blueprint = getBlueprint.execute(blueprintId, promoterId);
        blueprint.change(content);
        guard.requireOwnLogo(content.layout(), promoterId);
        return blueprints.save(blueprint);
    }
}
