package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.application.command.CreateContractCommand;
import com.gresk.modules.contract.domain.model.Contract;

public interface CreateContractUseCase {

    /** Un borrador con el siguiente número de la promotora y su marca. */
    Contract execute(CreateContractCommand command);
}
