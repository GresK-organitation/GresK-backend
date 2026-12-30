package com.gresk.modules.finance.domain.port.out;

import com.gresk.modules.finance.domain.model.SupplierInvoice;
import com.gresk.modules.finance.domain.model.SupplierInvoiceId;
import com.gresk.modules.finance.domain.model.valueobject.CostLineId;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Optional;

public interface SupplierInvoiceRepository {

    SupplierInvoice save(SupplierInvoice invoice);

    Optional<SupplierInvoice> findByIdAndPromoterId(SupplierInvoiceId id, PromoterId promoterId);

    boolean existsByCostLine(CostLineId costLineId);

    /** Si la promotora ya tiene esa factura de ese proveedor en algún concierto, sin mirar mayúsculas. */
    boolean existsByNumber(PromoterId promoterId, String supplierName, String invoiceNumber);

    /** De la más reciente a la más antigua. */
    PageResult<SupplierInvoice> findByEvent(EventId eventId, PromoterId promoterId, PageQuery page);
}
