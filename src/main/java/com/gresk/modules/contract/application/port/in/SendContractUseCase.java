package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.domain.model.Contract;

import java.util.UUID;

public interface SendContractUseCase {

    /** Marca como enviado un borrador que se ha mandado por fuera de la aplicación. */
    Contract execute(UUID contractId, UUID promoterId);
}
