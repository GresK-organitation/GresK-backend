package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.domain.model.ContractVersion;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

public interface ListContractVersionsUseCase {

    /** La última primero. */
    PageResult<ContractVersion> execute(UUID contractId, UUID promoterId, PageQuery page);
}
