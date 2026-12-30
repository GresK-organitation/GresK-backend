package com.gresk.modules.quotation.application.port.in;

import com.gresk.modules.quotation.domain.model.SupplierUsageSummary;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Con qué proveedores ha contado la promotora y cuánto, para pintar el directorio sin una consulta por cada uno. */
public interface SummarizeSupplierUsageUseCase {

    PageResult<SupplierUsageSummary> execute(UUID promoterId, PageQuery page);
}
