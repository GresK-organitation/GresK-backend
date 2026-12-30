package com.gresk.modules.supplier.application.usecase;

import com.gresk.modules.supplier.application.port.in.GetSupplierUseCase;
import com.gresk.modules.supplier.domain.model.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetSupplierService implements GetSupplierUseCase {

    private final SupplierLookup lookup;

    @Override
    public Supplier execute(UUID supplierId, UUID promoterId) {
        return lookup.get(supplierId, promoterId);
    }
}
