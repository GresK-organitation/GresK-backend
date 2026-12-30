package com.gresk.modules.promoter.application.port.in;

import com.gresk.modules.promoter.application.dto.PromoterDashboard;

import java.util.UUID;

/** Perfil, cifras de venta y demanda en su ciudad de una promotora con la cuenta activa. */
public interface GetPromoterDashboardUseCase {

    PromoterDashboard execute(UUID promoterId);
}
