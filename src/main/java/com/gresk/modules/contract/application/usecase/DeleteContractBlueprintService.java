package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.port.in.DeleteContractBlueprintUseCase;
import com.gresk.modules.contract.application.port.in.GetContractBlueprintUseCase;
import com.gresk.modules.contract.domain.model.ContractBlueprint;
import com.gresk.modules.contract.domain.port.out.ContractBlueprintRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class DeleteContractBlueprintService implements DeleteContractBlueprintUseCase {

    private final GetContractBlueprintUseCase getBlueprint;
    private final ContractBlueprintRepository blueprints;

    @Override
    public void execute(UUID blueprintId, UUID promoterId) {
        ContractBlueprint blueprint = getBlueprint.execute(blueprintId, promoterId);
        blueprint.requireEditable();
        blueprints.delete(blueprint);
    }
}
