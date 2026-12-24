package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.domain.model.Contract;

import java.util.UUID;

public interface ReopenContractUseCase {

    /** Devuelve a borrador un contrato enviado. Antes guarda una versión de cómo se envió. */
    Contract execute(UUID contractId, UUID promoterId);
}
