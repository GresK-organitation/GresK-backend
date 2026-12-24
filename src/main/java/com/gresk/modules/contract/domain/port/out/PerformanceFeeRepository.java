package com.gresk.modules.contract.domain.port.out;

import com.gresk.modules.contract.api.PerformanceFeeView;
import com.gresk.shared.domain.id.PromoterId;

import java.util.List;
import java.util.UUID;

/** Lee lo justo de los contratos de actuación para pagarlos. El caché más alto, primero. */
public interface PerformanceFeeRepository {

    List<PerformanceFeeView> findAll(PromoterId promoterId);

    /** @param eventId {@code null} si la producción no tiene ficha de venta */
    List<PerformanceFeeView> findByShow(UUID showId, UUID eventId, PromoterId promoterId);
}
