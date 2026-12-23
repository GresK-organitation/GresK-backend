package com.gresk.modules.rider.application.port.in;

import com.gresk.modules.rider.domain.model.RiderAlert;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Los avisos sin leer, el último primero. */
public interface GetRiderAlertsUseCase {

    PageResult<RiderAlert> execute(UUID promoterId, PageQuery page);
}
