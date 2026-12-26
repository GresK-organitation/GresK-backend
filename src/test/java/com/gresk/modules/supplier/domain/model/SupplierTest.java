package com.gresk.modules.supplier.domain.model;

import com.gresk.modules.supplier.api.SupplierCategory;
import com.gresk.modules.supplier.domain.exception.CatalogItemNotFoundException;
import com.gresk.modules.supplier.domain.exception.InvalidSupplierException;
import com.gresk.modules.supplier.domain.exception.SupplierInactiveException;
import com.gresk.modules.supplier.domain.model.valueobject.CatalogItemDetails;
import com.gresk.modules.supplier.domain.model.valueobject.PricingUnit;
import com.gresk.modules.supplier.domain.model.valueobject.SupplierContact;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SupplierTest {

    private static final Money PRICE = Money.of(new BigDecimal("350.50"), "EUR");

    private final Supplier supplier = Supplier.create(PromoterId.generate(), " Sonido Norte ", Set.of(SupplierCategory.SOUND), SupplierContact.NONE, " ");

    @Test
    void nuevo_estaActivoYSinPrecios() {
        assertThat(supplier.getName()).isEqualTo("Sonido Norte");
        assertThat(supplier.getServiceCity()).isNull();
        assertThat(supplier.isActive()).isTrue();
        assertThat(supplier.getCatalog()).isEmpty();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  "})
    void sinNombre_noVale(String name) {
        assertThatThrownBy(() -> Supplier.create(PromoterId.generate(), name, Set.of(), SupplierContact.NONE, null))
                .isInstanceOf(InvalidSupplierException.class);
        assertThatThrownBy(() -> new CatalogItemDetails(SupplierCategory.SOUND, name, PRICE, PricingUnit.FLAT, null, null))
                .isInstanceOf(InvalidSupplierException.class);
    }

    @Test
    void precio_necesitaCategoriaImporteYUnidad_yUnPlazoQueNoSeaNegativo() {
        assertThatThrownBy(() -> new CatalogItemDetails(null, "PA", PRICE, PricingUnit.FLAT, null, null)).isInstanceOf(InvalidSupplierException.class);
        assertThatThrownBy(() -> new CatalogItemDetails(SupplierCategory.SOUND, "PA", null, PricingUnit.FLAT, null, null))
                .isInstanceOf(InvalidSupplierException.class);
        assertThatThrownBy(() -> new CatalogItemDetails(SupplierCategory.SOUND, "PA", PRICE, null, null, null)).isInstanceOf(InvalidSupplierException.class);
        assertThatThrownBy(() -> new CatalogItemDetails(SupplierCategory.SOUND, "PA", PRICE, PricingUnit.FLAT, -1, null))
                .isInstanceOf(InvalidSupplierException.class);
    }

    @Test
    void addCatalogItem_seAnadeAlFinal() {
        CatalogItem first = supplier.addCatalogItem(details("PA"));
        CatalogItem second = supplier.addCatalogItem(details("Monitores"));
        assertThat(supplier.getCatalog()).isEqualTo(List.of(first, second));
        assertThat(first.active()).isTrue();
    }

    @Test
    void offer_soloDeSuCatalogo() {
        CatalogItem item = supplier.addCatalogItem(details("PA"));
        assertThat(supplier.offer(item.id())).isEqualTo(new CatalogOffer(supplier.getId(), supplier.getName(), item));
        assertThatThrownBy(() -> supplier.offer(UUID.randomUUID())).isInstanceOf(CatalogItemNotFoundException.class);
    }

    @Test
    void offer_deUnPrecioRetirado_noExiste() {
        CatalogItem retired = new CatalogItem(UUID.randomUUID(), details("PA"), false);
        Supplier saved = Supplier.reconstitute(supplier.getId(), supplier.getPromoterId(), "Sonido", Set.of(), SupplierContact.NONE, null, true,
                List.of(retired), supplier.getCreatedAt());
        assertThatThrownBy(() -> saved.offer(retired.id())).isInstanceOf(CatalogItemNotFoundException.class);
    }

    @Test
    void deactivate_dejaDeOfrecerSusPrecios() {
        CatalogItem item = supplier.addCatalogItem(details("PA"));
        supplier.deactivate();
        assertThat(supplier.isActive()).isFalse();
        assertThatThrownBy(() -> supplier.offer(item.id())).isInstanceOf(SupplierInactiveException.class);
    }

    @Test
    void contacto_puedeSerSoloUnTelefono() {
        assertThat(new SupplierContact(" ", "", " 600 ")).isEqualTo(new SupplierContact(null, null, "600"));
    }

    @Test
    void filtro_unaCiudadEnBlancoNoFiltra() {
        assertThat(new SupplierFilter(null, " ", false).city()).isNull();
        assertThat(new SupplierFilter(null, " Girona ", false).city()).isEqualTo("Girona");
    }

    private static CatalogItemDetails details(String name) {
        return new CatalogItemDetails(SupplierCategory.SOUND, name, PRICE, PricingUnit.PER_DAY, 3, null);
    }
}
