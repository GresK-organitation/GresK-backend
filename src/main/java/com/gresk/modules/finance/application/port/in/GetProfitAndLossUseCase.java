package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.domain.model.valueobject.ProfitAndLoss;

import java.util.UUID;

/** Cómo va el dinero de un concierto: con los gastos de su producción o, si no tiene, con su presupuesto. */
public interface GetProfitAndLossUseCase {

    ProfitAndLoss execute(UUID eventId, UUID promoterId);
}
