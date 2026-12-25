package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.application.dto.SettlementDetails;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Las liquidaciones de la promotora, la más reciente primero. */
public interface ListSettlementsUseCase {

    PageResult<SettlementDetails> execute(UUID promoterId, PageQuery page);
}
