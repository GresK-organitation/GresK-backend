package com.gresk.modules.supplier.application.usecase;

import com.gresk.modules.supplier.application.port.in.DeactivateSupplierUseCase;
import com.gresk.modules.supplier.domain.model.Supplier;
import com.gresk.modules.supplier.domain.port.out.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class DeactivateSupplierService implements DeactivateSupplierUseCase {

    private final SupplierLookup lookup;
    private final SupplierRepository suppliers;

    @Override
    public Supplier execute(UUID supplierId, UUID promoterId) {
        Supplier supplier = lookup.get(supplierId, promoterId);
        supplier.deactivate();
        return suppliers.save(supplier);
    }
}
