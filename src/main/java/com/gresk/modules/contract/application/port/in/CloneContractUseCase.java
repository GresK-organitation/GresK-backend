package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.domain.model.Contract;

import java.util.UUID;

public interface CloneContractUseCase {

    /** Un borrador nuevo, con otro número, el mismo contenido y los mismos vínculos. */
    Contract execute(UUID contractId, UUID promoterId);
}
