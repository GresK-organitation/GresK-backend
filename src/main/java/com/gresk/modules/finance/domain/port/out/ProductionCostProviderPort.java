package com.gresk.modules.finance.domain.port.out;

import com.gresk.modules.finance.domain.model.valueobject.CostSubcategory;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Costes del registro de gastos de la producción vinculada a un evento. */
public interface ProductionCostProviderPort {

    /** Vacío si el evento no tiene producción o esta aún no tiene gastos apuntados. */
    Optional<List<Cost>> costsOfEvent(UUID eventId, PromoterId promoterId);

    /** @param amount el real o, si aún no hay factura, el previsto; sin IVA. */
    record Cost(CostSubcategory category, BigDecimal amount, boolean variable) {}
}
