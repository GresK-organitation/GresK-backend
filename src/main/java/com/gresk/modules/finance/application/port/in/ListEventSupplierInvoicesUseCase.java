package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.domain.model.SupplierInvoice;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Las facturas recibidas de un concierto, la más reciente primero. */
public interface ListEventSupplierInvoicesUseCase {

    PageResult<SupplierInvoice> execute(UUID eventId, UUID promoterId, PageQuery page);
}
