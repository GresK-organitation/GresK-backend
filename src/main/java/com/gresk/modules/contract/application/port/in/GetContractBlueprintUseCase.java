package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.domain.model.ContractBlueprint;

import java.util.UUID;

/** Una plantilla propia o de GresK, con todo su contenido. */
public interface GetContractBlueprintUseCase {

    ContractBlueprint execute(UUID blueprintId, UUID promoterId);
}
