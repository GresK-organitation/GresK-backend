package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.domain.model.ContractBlueprint;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

public interface ListContractBlueprintsUseCase {

    /** Las de sistema primero y, después, las propias por nombre. */
    PageResult<ContractBlueprint> execute(UUID promoterId, PageQuery page);
}
