package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.domain.model.Contract;

import java.util.UUID;

/** Un contrato de la promotora. Si es de otra, no existe. */
public interface GetContractUseCase {

    Contract execute(UUID contractId, UUID promoterId);
}
