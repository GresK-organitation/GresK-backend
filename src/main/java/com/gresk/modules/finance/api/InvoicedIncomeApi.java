package com.gresk.modules.finance.api;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/** Los ingresos de un concierto que no son taquilla. */
public interface InvoicedIncomeApi {

    /** Por concierto y moneda. Los que no tienen facturas no salen. */
    List<InvoicedIncome> findByEvents(Collection<UUID> eventIds, UUID promoterId);
}
