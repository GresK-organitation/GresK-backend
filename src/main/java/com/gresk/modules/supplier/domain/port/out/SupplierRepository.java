package com.gresk.modules.supplier.domain.port.out;

import com.gresk.modules.supplier.domain.model.CatalogOffer;
import com.gresk.modules.supplier.domain.model.Supplier;
import com.gresk.modules.supplier.domain.model.SupplierFilter;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.SupplierId;

import java.util.List;
import java.util.Optional;

/** Los proveedores de cada promotora. Todas las lecturas están acotadas a la suya. */
public interface SupplierRepository {

    Supplier save(Supplier supplier);

    Optional<Supplier> findById(SupplierId id, PromoterId promoterId);

    /** Por nombre. */
    PageResult<Supplier> findPage(PromoterId promoterId, SupplierFilter filter, PageQuery page);

    /**
     * Los precios en vigor en esa moneda de los proveedores activos, solo en las categorías que cada uno tiene como especialidad.
     * Del más barato al más caro; a igual precio, por nombre del proveedor.
     */
    List<CatalogOffer> findOffersByPrice(PromoterId promoterId, String currency);
}
