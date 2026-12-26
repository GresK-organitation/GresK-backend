package com.gresk.modules.supplier.infrastructure.persistence.mapper;

import com.gresk.modules.supplier.domain.model.CatalogItem;
import com.gresk.modules.supplier.domain.model.CatalogOffer;
import com.gresk.modules.supplier.domain.model.Supplier;
import com.gresk.modules.supplier.domain.model.valueobject.CatalogItemDetails;
import com.gresk.modules.supplier.domain.model.valueobject.SupplierContact;
import com.gresk.modules.supplier.infrastructure.persistence.entity.CatalogItemEntity;
import com.gresk.modules.supplier.infrastructure.persistence.entity.SupplierEntity;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.SupplierId;
import com.gresk.shared.domain.valueobject.Money;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SupplierEntityMapper {

    public Supplier toDomain(SupplierEntity entity) {
        return Supplier.reconstitute(SupplierId.of(entity.getId()), PromoterId.of(entity.getPromoterId()), entity.getName(), entity.getSpecialties(),
                new SupplierContact(entity.getContactName(), entity.getContactEmail(), entity.getContactPhone()),
                entity.getServiceCity(), entity.isActive(), entity.getCatalog().stream().map(this::toDomain).toList(), entity.getCreatedAt());
    }

    public CatalogOffer toOffer(CatalogItemEntity entity) {
        return new CatalogOffer(SupplierId.of(entity.getSupplier().getId()), entity.getSupplier().getName(), toDomain(entity));
    }

    public SupplierEntity toEntity(Supplier supplier) {
        SupplierContact contact = supplier.getContact();
        SupplierEntity entity = SupplierEntity.builder()
                .id(supplier.getId().value()).promoterId(supplier.getPromoterId().value()).name(supplier.getName())
                .contactName(contact.name()).contactEmail(contact.email()).contactPhone(contact.phone())
                .serviceCity(supplier.getServiceCity()).active(supplier.isActive()).createdAt(supplier.getCreatedAt())
                .build();
        entity.getSpecialties().addAll(supplier.getSpecialties());
        List<CatalogItem> catalog = supplier.getCatalog();
        for (int position = 0; position < catalog.size(); position++) {
            entity.getCatalog().add(toEntity(catalog.get(position), position, entity));
        }
        return entity;
    }

    private CatalogItem toDomain(CatalogItemEntity entity) {
        return new CatalogItem(entity.getId(), new CatalogItemDetails(entity.getCategory(), entity.getItemName(),
                Money.of(entity.getUnitPriceAmount(), entity.getUnitPriceCurrency()), entity.getPricingUnit(), entity.getLeadTimeDays(),
                entity.getNotes()), entity.isActive());
    }

    private CatalogItemEntity toEntity(CatalogItem item, int position, SupplierEntity supplier) {
        CatalogItemDetails details = item.details();
        return CatalogItemEntity.builder()
                .id(item.id()).supplier(supplier).category(details.category()).itemName(details.name())
                .unitPriceAmount(details.unitPrice().amount()).unitPriceCurrency(details.unitPrice().currency())
                .pricingUnit(details.pricingUnit()).leadTimeDays(details.leadTimeDays()).active(item.active()).notes(details.notes())
                .position(position)
                .build();
    }
}
