package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.domain.model.ContractBlueprint;
import com.gresk.modules.contract.domain.model.valueobject.BlueprintContent;

import java.util.UUID;

/** Las plantillas de contrato de la promotora. */
public interface SaveContractBlueprintUseCase {

    ContractBlueprint create(UUID promoterId, BlueprintContent content);

    /** Los contratos que ya se han hecho con ella no cambian. */
    ContractBlueprint update(UUID blueprintId, UUID promoterId, BlueprintContent content);
}
