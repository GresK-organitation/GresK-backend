package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.application.command.UpdateContractCommand;
import com.gresk.modules.contract.domain.model.Contract;

public interface UpdateContractUseCase {

    /** Solo en borrador. */
    Contract execute(UpdateContractCommand command);
}
