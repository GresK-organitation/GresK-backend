package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.domain.model.AuditTrailEntry;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

public interface GetContractAuditTrailUseCase {

    /** Todo lo que ha pasado con el contrato, lo último primero. */
    PageResult<AuditTrailEntry> execute(UUID contractId, UUID promoterId, PageQuery page);
}
