package com.gresk.modules.rider.domain.port.out;

import com.gresk.modules.rider.domain.model.AlertId;
import com.gresk.modules.rider.domain.model.RiderAlert;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Optional;

public interface RiderAlertRepository {

    RiderAlert save(RiderAlert alert);

    /** Vacío si no existe o es de otra promotora. */
    Optional<RiderAlert> findByIdAndPromoter(AlertId id, PromoterId promoterId);

    /** El último primero. */
    PageResult<RiderAlert> findUnread(PromoterId promoterId, PageQuery page);
}
