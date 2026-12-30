package com.gresk.modules.finance.domain.port.out;

import com.gresk.modules.finance.api.InvoicedIncome;
import com.gresk.modules.finance.domain.model.Invoice;
import com.gresk.modules.finance.domain.model.InvoiceId;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository {

    /**
     * De una factura que ya existe solo guarda el estado.
     *
     * @throws com.gresk.modules.finance.domain.exception.InvoiceAlreadyRectifiedException si rectifica una que ya lo está
     */
    Invoice save(Invoice invoice);

    Optional<Invoice> findByIdAndPromoterId(InvoiceId id, PromoterId promoterId);

    /** Si alguna rectificativa corrige esa factura. */
    boolean isRectified(InvoiceId id);

    /** La base imponible de sus facturas y rectificativas, por concierto y moneda. */
    List<InvoicedIncome> sumByEvents(Collection<EventId> eventIds, PromoterId promoterId);

    /** De la más reciente a la más antigua. */
    PageResult<Invoice> findByEvent(EventId eventId, PromoterId promoterId, PageQuery page);
}
