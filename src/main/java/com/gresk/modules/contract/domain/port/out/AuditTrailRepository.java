package com.gresk.modules.contract.domain.port.out;

import com.gresk.modules.contract.domain.model.AuditTrailEntry;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ContractId;

/** Solo añade y lee: el registro de un contrato no se cambia ni se borra. */
public interface AuditTrailRepository {

    void append(AuditTrailEntry entry);

    /** Lo último primero. */
    PageResult<AuditTrailEntry> findPage(ContractId contractId, PageQuery page);
}
