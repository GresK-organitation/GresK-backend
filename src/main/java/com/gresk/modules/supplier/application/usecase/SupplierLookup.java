package com.gresk.modules.supplier.application.usecase;

import com.gresk.modules.supplier.domain.exception.SupplierNotFoundException;
import com.gresk.modules.supplier.domain.model.Supplier;
import com.gresk.modules.supplier.domain.port.out.SupplierRepository;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.SupplierId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Busca un proveedor de una promotora. El de otra, como si no existiera. */
@Component
@RequiredArgsConstructor
class SupplierLookup {

    private final SupplierRepository suppliers;

    Supplier get(UUID supplierId, UUID promoterId) {
        return suppliers.findById(SupplierId.of(supplierId), PromoterId.of(promoterId)).orElseThrow(() -> new SupplierNotFoundException(supplierId));
    }
}
