package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.domain.model.Invoice;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Las facturas emitidas de un concierto, la más reciente primero. */
public interface ListEventInvoicesUseCase {

    PageResult<Invoice> execute(UUID eventId, UUID promoterId, PageQuery page);
}
