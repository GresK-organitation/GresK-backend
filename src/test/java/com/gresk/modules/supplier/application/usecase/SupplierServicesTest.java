package com.gresk.modules.supplier.application.usecase;

import com.gresk.modules.supplier.api.SupplierCategory;
import com.gresk.modules.supplier.api.SupplierOfferView;
import com.gresk.modules.supplier.application.command.RegisterSupplierCommand;
import com.gresk.modules.supplier.domain.exception.SupplierInactiveException;
import com.gresk.modules.supplier.domain.exception.SupplierNotFoundException;
import com.gresk.modules.supplier.domain.model.CatalogItem;
import com.gresk.modules.supplier.domain.model.CatalogOffer;
import com.gresk.modules.supplier.domain.model.Supplier;
import com.gresk.modules.supplier.domain.model.SupplierFilter;
import com.gresk.modules.supplier.domain.model.valueobject.CatalogItemDetails;
import com.gresk.modules.supplier.domain.model.valueobject.PricingUnit;
import com.gresk.modules.supplier.domain.model.valueobject.SupplierContact;
import com.gresk.modules.supplier.domain.port.out.SupplierRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.SupplierId;
import com.gresk.shared.domain.valueobject.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SupplierServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID OTHER = UUID.randomUUID();

    private final InMemorySuppliers suppliers = new InMemorySuppliers();
    private final SupplierLookup lookup = new SupplierLookup(suppliers);
    private final RegisterSupplierService register = new RegisterSupplierService(suppliers);
    private final AddCatalogItemService addItem = new AddCatalogItemService(lookup, suppliers);
    private final DeactivateSupplierService deactivate = new DeactivateSupplierService(lookup, suppliers);
    private final GetSupplierService get = new GetSupplierService(lookup);
    private final SupplierApiService api = new SupplierApiService(lookup, suppliers);

    @Test
    void alta_precioYBaja_quedanGuardados() {
        UUID id = supplier("Norte");
        CatalogItem item = addItem.execute(id, PROMOTER, price("PA", "300"));
        assertThat(get.execute(id, PROMOTER).getCatalog()).containsExactly(item);
        deactivate.execute(id, PROMOTER);
        assertThat(get.execute(id, PROMOTER).isActive()).isFalse();
    }

    @Test
    void ajeno_esComoSiNoExistiera() {
        UUID id = supplier("Norte");
        CatalogItem item = addItem.execute(id, PROMOTER, price("PA", "300"));
        assertThatThrownBy(() -> get.execute(id, OTHER)).isInstanceOf(SupplierNotFoundException.class);
        assertThatThrownBy(() -> addItem.execute(id, OTHER, price("PA", "1"))).isInstanceOf(SupplierNotFoundException.class);
        assertThatThrownBy(() -> deactivate.execute(id, OTHER)).isInstanceOf(SupplierNotFoundException.class);
        assertThatThrownBy(() -> api.getOffer(id, item.id(), OTHER)).isInstanceOf(SupplierNotFoundException.class);
        assertThat(get.execute(id, PROMOTER).isActive()).isTrue();
        assertThat(new SearchSuppliersService(suppliers).execute(OTHER, new SupplierFilter(null, null, false), PageQuery.of(0, 20)).content()).isEmpty();
    }

    @Test
    void getOffer_daElPrecioDeUnProveedorActivo() {
        UUID id = supplier("Norte");
        CatalogItem item = addItem.execute(id, PROMOTER, price("PA", "300"));
        assertThat(api.getOffer(id, item.id(), PROMOTER)).isEqualTo(new SupplierOfferView(id, "Norte", item.id(), "PA", euros("300")));
        deactivate.execute(id, PROMOTER);
        assertThatThrownBy(() -> api.getOffer(id, item.id(), PROMOTER)).isInstanceOf(SupplierInactiveException.class);
    }

    @Test
    void findCheapestOffers_unaPorCategoria() {
        addItem.execute(supplier("Caro"), PROMOTER, price("PA", "300"));
        UUID cheap = supplier("Barato");
        CatalogItem best = addItem.execute(cheap, PROMOTER, price("PA", "299.99"));
        assertThat(api.findCheapestOffers(PROMOTER, "EUR"))
                .isEqualTo(Map.of(SupplierCategory.SOUND, new SupplierOfferView(cheap, "Barato", best.id(), "PA", euros("299.99"))));
        assertThat(api.findCheapestOffers(PROMOTER, "USD")).isEmpty();
    }

    private UUID supplier(String name) {
        return register.execute(PROMOTER, new RegisterSupplierCommand(name, Set.of(SupplierCategory.SOUND), SupplierContact.NONE, null)).getId().value();
    }

    private static CatalogItemDetails price(String name, String amount) {
        return new CatalogItemDetails(SupplierCategory.SOUND, name, euros(amount), PricingUnit.FLAT, null, null);
    }

    private static Money euros(String amount) {
        return Money.of(new BigDecimal(amount), "EUR");
    }

    private static final class InMemorySuppliers implements SupplierRepository {

        private final Map<SupplierId, Supplier> saved = new LinkedHashMap<>();

        @Override
        public Supplier save(Supplier supplier) {
            saved.put(supplier.getId(), supplier);
            return supplier;
        }

        @Override
        public Optional<Supplier> findById(SupplierId id, PromoterId promoterId) {
            return Optional.ofNullable(saved.get(id)).filter(supplier -> supplier.getPromoterId().equals(promoterId));
        }

        @Override
        public PageResult<Supplier> findPage(PromoterId promoterId, SupplierFilter filter, PageQuery page) {
            List<Supplier> found = saved.values().stream().filter(supplier -> supplier.getPromoterId().equals(promoterId)).toList();
            return new PageResult<>(found, page, found.size());
        }

        @Override
        public List<CatalogOffer> findOffersByPrice(PromoterId promoterId, String currency) {
            return saved.values().stream().filter(supplier -> supplier.getPromoterId().equals(promoterId))
                    .flatMap(supplier -> supplier.getCatalog().stream().map(item -> new CatalogOffer(supplier.getId(), supplier.getName(), item)))
                    .filter(offer -> offer.item().details().unitPrice().currency().equals(currency))
                    .sorted(Comparator.comparing(offer -> offer.item().details().unitPrice().amount())).toList();
        }
    }
}
