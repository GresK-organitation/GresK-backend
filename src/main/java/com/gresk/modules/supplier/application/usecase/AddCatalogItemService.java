package com.gresk.modules.supplier.application.usecase;

import com.gresk.modules.supplier.application.port.in.AddCatalogItemUseCase;
import com.gresk.modules.supplier.domain.model.CatalogItem;
import com.gresk.modules.supplier.domain.model.Supplier;
import com.gresk.modules.supplier.domain.model.valueobject.CatalogItemDetails;
import com.gresk.modules.supplier.domain.port.out.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AddCatalogItemService implements AddCatalogItemUseCase {

    private final SupplierLookup lookup;
    private final SupplierRepository suppliers;

    @Override
    public CatalogItem execute(UUID supplierId, UUID promoterId, CatalogItemDetails details) {
        Supplier supplier = lookup.get(supplierId, promoterId);
        CatalogItem item = supplier.addCatalogItem(details);
        suppliers.save(supplier);
        return item;
    }
}
