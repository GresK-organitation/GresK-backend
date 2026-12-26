package com.gresk.modules.supplier.domain.model;

import com.gresk.modules.supplier.api.SupplierCategory;
import com.gresk.modules.supplier.domain.exception.CatalogItemNotFoundException;
import com.gresk.modules.supplier.domain.exception.InvalidSupplierException;
import com.gresk.modules.supplier.domain.exception.SupplierInactiveException;
import com.gresk.modules.supplier.domain.model.valueobject.CatalogItemDetails;
import com.gresk.modules.supplier.domain.model.valueobject.SupplierContact;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.SupplierId;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Un proveedor del directorio de una promotora, con sus precios. */
@Getter
public final class Supplier {

    private final SupplierId id;
    private final PromoterId promoterId;
    private final String name;
    private final Set<SupplierCategory> specialties;
    private final SupplierContact contact;
    private final String serviceCity;
    private boolean active;
    /** En el orden en que se añadieron. */
    private List<CatalogItem> catalog;
    private final Instant createdAt;

    private Supplier(SupplierId id, PromoterId promoterId, String name, Set<SupplierCategory> specialties, SupplierContact contact,
                     String serviceCity, boolean active, List<CatalogItem> catalog, Instant createdAt) {
        this.id = id;
        this.promoterId = promoterId;
        this.name = name;
        this.specialties = Set.copyOf(specialties);
        this.contact = contact;
        this.serviceCity = serviceCity;
        this.active = active;
        this.catalog = List.copyOf(catalog);
        this.createdAt = createdAt;
    }

    public static Supplier create(PromoterId promoterId, String name, Set<SupplierCategory> specialties, SupplierContact contact, String serviceCity) {
        if (name == null || name.isBlank()) throw new InvalidSupplierException("El proveedor necesita un nombre.");
        return new Supplier(SupplierId.generate(), promoterId, name.trim(), specialties, contact,
                serviceCity == null || serviceCity.isBlank() ? null : serviceCity.trim(), true, List.of(), Instant.now());
    }

    public static Supplier reconstitute(SupplierId id, PromoterId promoterId, String name, Set<SupplierCategory> specialties, SupplierContact contact,
                                        String serviceCity, boolean active, List<CatalogItem> catalog, Instant createdAt) {
        return new Supplier(id, promoterId, name, specialties, contact, serviceCity, active, catalog, createdAt);
    }

    public CatalogItem addCatalogItem(CatalogItemDetails details) {
        CatalogItem item = CatalogItem.create(details);
        List<CatalogItem> extended = new ArrayList<>(catalog);
        extended.add(item);
        catalog = List.copyOf(extended);
        return item;
    }

    /** El precio, si se puede contar con el proveedor. */
    public CatalogOffer offer(UUID catalogItemId) {
        if (!active) throw new SupplierInactiveException(id.value());
        return catalog.stream().filter(item -> item.id().equals(catalogItemId) && item.active()).findFirst()
                .map(item -> new CatalogOffer(id, name, item))
                .orElseThrow(() -> new CatalogItemNotFoundException(catalogItemId));
    }

    /** De baja: sigue en el directorio y en las cotizaciones donde ya estaba, pero no se le asigna nada nuevo. */
    public void deactivate() {
        active = false;
    }
}
