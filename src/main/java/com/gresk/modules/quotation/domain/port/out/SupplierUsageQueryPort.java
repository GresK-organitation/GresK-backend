package com.gresk.modules.quotation.domain.port.out;

import com.gresk.modules.quotation.domain.model.SupplierUsageLine;
import com.gresk.modules.quotation.domain.model.SupplierUsageSummary;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.SupplierId;

/**
 * Modelo de lectura: dónde se ha contado con cada proveedor. Sale de las líneas de cotización, que son lo único que une a un proveedor
 * con un concierto.
 */
public interface SupplierUsageQueryPort {

    /** Un resumen por proveedor con alguna línea en cotizaciones de la promotora, el usado más recientemente primero. */
    PageResult<SupplierUsageSummary> summarize(PromoterId promoterId, PageQuery page);

    /** Las líneas que pone un proveedor, de la más reciente a la más antigua. */
    PageResult<SupplierUsageLine> findLines(PromoterId promoterId, SupplierId supplierId, PageQuery page);
}
