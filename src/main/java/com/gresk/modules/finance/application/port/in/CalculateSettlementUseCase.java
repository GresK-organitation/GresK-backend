package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.application.dto.SettlementDetails;

import java.util.UUID;

/** Calcula la liquidación con la taquilla de ahora, o recalcula su borrador. */
public interface CalculateSettlementUseCase {

    SettlementDetails execute(UUID agreementId, UUID promoterId);
}
