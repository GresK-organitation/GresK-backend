package com.gresk.modules.contract.application.port.in;

import java.util.UUID;

public interface DeleteContractBlueprintUseCase {

    void execute(UUID blueprintId, UUID promoterId);
}
