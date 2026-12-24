package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.application.dto.ContractWithLook;

public interface GetPublicContractUseCase {

    /** El contrato de ese enlace, si funciona y ya se ha enviado. Cuenta la visita. */
    ContractWithLook execute(String shareToken);
}
