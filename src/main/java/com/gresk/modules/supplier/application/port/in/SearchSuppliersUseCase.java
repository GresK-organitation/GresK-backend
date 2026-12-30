package com.gresk.modules.supplier.application.port.in;

import com.gresk.modules.supplier.domain.model.Supplier;
import com.gresk.modules.supplier.domain.model.SupplierFilter;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** El directorio de la promotora, por nombre. */
public interface SearchSuppliersUseCase {

    PageResult<Supplier> execute(UUID promoterId, SupplierFilter filter, PageQuery page);
}
