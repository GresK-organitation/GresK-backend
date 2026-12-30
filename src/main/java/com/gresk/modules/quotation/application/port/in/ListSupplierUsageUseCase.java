package com.gresk.modules.quotation.application.port.in;

import com.gresk.modules.quotation.domain.model.SupplierUsageLine;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** En qué conciertos se ha contado con un proveedor. Vacío si nunca o si es de otra promotora. */
public interface ListSupplierUsageUseCase {

    PageResult<SupplierUsageLine> execute(UUID supplierId, UUID promoterId, PageQuery page);
}
