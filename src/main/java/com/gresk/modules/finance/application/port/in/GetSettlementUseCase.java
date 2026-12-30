package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.application.dto.SettlementDetails;

import java.util.UUID;

/** Una liquidación con su acuerdo. */
public interface GetSettlementUseCase {

    SettlementDetails execute(UUID settlementId, UUID promoterId);
}
