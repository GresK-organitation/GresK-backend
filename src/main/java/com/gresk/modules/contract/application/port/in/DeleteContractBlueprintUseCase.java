package com.gresk.modules.contract.application.port.in;

import java.util.UUID;

/** Borra una plantilla propia. Las de GresK no se pueden borrar. */
public interface DeleteContractBlueprintUseCase {

    void execute(UUID blueprintId, UUID promoterId);
}
