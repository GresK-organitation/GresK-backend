package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.domain.model.valueobject.Counterparty;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

public interface ListCounterpartiesUseCase {

    /** Con quién ha hecho contratos la promotora, con sus últimos datos. */
    PageResult<Counterparty> execute(UUID promoterId, PageQuery page);
}
