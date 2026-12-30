package com.gresk.modules.supplier.application.usecase;

import com.gresk.modules.supplier.api.SupplierApi;
import com.gresk.modules.supplier.api.SupplierCategory;
import com.gresk.modules.supplier.api.SupplierOfferView;
import com.gresk.modules.supplier.domain.model.CatalogOffer;
import com.gresk.modules.supplier.domain.port.out.SupplierRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class SupplierApiService implements SupplierApi {

    private final SupplierLookup lookup;
    private final SupplierRepository suppliers;

    @Override
    public Map<SupplierCategory, SupplierOfferView> findCheapestOffers(UUID promoterId, String currency) {
        Map<SupplierCategory, SupplierOfferView> cheapest = new EnumMap<>(SupplierCategory.class);
        for (CatalogOffer offer : suppliers.findOffersByPrice(PromoterId.of(promoterId), currency)) {
            cheapest.putIfAbsent(offer.item().details().category(), toView(offer));
        }
        return cheapest;
    }

    @Override
    public SupplierOfferView getOffer(UUID supplierId, UUID catalogItemId, UUID promoterId) {
        return toView(lookup.get(supplierId, promoterId).offer(catalogItemId));
    }

    private static SupplierOfferView toView(CatalogOffer offer) {
        return new SupplierOfferView(offer.supplierId().value(), offer.supplierName(), offer.item().id(), offer.item().details().name(),
                offer.item().details().unitPrice());
    }
}
