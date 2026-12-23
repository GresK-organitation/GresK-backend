package com.gresk.modules.supplier.infrastructure.web.mapper;

import com.gresk.modules.supplier.domain.model.CatalogItem;
import com.gresk.modules.supplier.domain.model.Supplier;
import com.gresk.modules.supplier.domain.model.valueobject.CatalogItemDetails;
import com.gresk.modules.supplier.domain.model.valueobject.SupplierContact;
import com.gresk.modules.supplier.infrastructure.web.dto.CatalogItemResponse;
import com.gresk.modules.supplier.infrastructure.web.dto.SupplierResponse;
import org.springframework.stereotype.Component;

import java.util.TreeSet;

@Component
public class SupplierWebMapper {

    public SupplierResponse toResponse(Supplier supplier) {
        SupplierContact contact = supplier.getContact();
        return new SupplierResponse(supplier.getId().value(), supplier.getPromoterId().value(), supplier.getName(),
                new TreeSet<>(supplier.getSpecialties()), contact.name(), contact.email(), contact.phone(), supplier.getServiceCity(),
                supplier.isActive(), supplier.getCatalog().stream().map(this::toResponse).toList(), supplier.getCreatedAt());
    }

    public CatalogItemResponse toResponse(CatalogItem item) {
        CatalogItemDetails details = item.details();
        return new CatalogItemResponse(item.id(), details.category(), details.name(), details.unitPrice().amount(), details.unitPrice().currency(),
                details.pricingUnit(), details.leadTimeDays(), item.active(), details.notes());
    }
}
