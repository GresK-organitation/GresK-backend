package com.gresk.modules.supplier.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.modules.supplier.api.SupplierApi;
import com.gresk.modules.supplier.api.SupplierCategory;
import com.gresk.modules.supplier.api.SupplierOfferView;
import com.gresk.shared.domain.valueobject.Money;
import com.gresk.support.CommunityIntegrationTest;
import com.gresk.support.Concurrently;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;

import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** El directorio de proveedores de una promotora, por HTTP y contra PostgreSQL. */
class SupplierLifecycleIT extends CommunityIntegrationTest {

    private static final String BASE = "/api/v1/suppliers";
    private static final UUID OTHER = UUID.fromString("11111111-1111-1111-1111-111111111102");

    @Autowired private SupplierApi api;

    @Test
    @DisplayName("Alta con contacto y especialidades, y precios en su catálogo")
    void altaYCatalogo() throws Exception {
        JsonNode created = expect(send(post(BASE), """
                {"name":"Sonido Norte","specialties":["SOUND","LIGHTING"],"contactName":"Eva","contactEmail":"eva@example.com",
                 "contactPhone":"600","serviceCity":"Girona"}"""), 201);
        String url = BASE + "/" + created.get("id").asText();
        assertThat(created.get("promoterId").asText()).isEqualTo(PROMOTER.toString());
        assertThat(created.get("active").asBoolean()).isTrue();
        assertThat(created.get("catalog")).isEmpty();

        JsonNode item = expect(send(post(url + "/catalog-items"), """
                {"category":"SOUND","itemName":"PA 5 kW","unitPriceAmount":350.50,"unitPriceCurrency":"EUR","pricingUnit":"PER_DAY",
                 "leadTimeDays":3,"notes":"Con técnico"}"""), 201);
        assertThat(item.get("itemName").asText()).isEqualTo("PA 5 kW");
        assertThat(item.get("active").asBoolean()).isTrue();

        JsonNode read = expect(mine(get(url)), 200);
        assertThat(read.get("name").asText()).isEqualTo("Sonido Norte");
        assertThat(read.get("specialties")).extracting(JsonNode::asText).containsExactlyInAnyOrder("SOUND", "LIGHTING");
        assertThat(read.get("contactName").asText()).isEqualTo("Eva");
        assertThat(read.get("contactEmail").asText()).isEqualTo("eva@example.com");
        assertThat(read.get("contactPhone").asText()).isEqualTo("600");
        assertThat(read.at("/catalog/0/unitPriceAmount").decimalValue()).isEqualByComparingTo("350.50");
        assertThat(read.at("/catalog/0/pricingUnit").asText()).isEqualTo("PER_DAY");
        assertThat(read.at("/catalog/0/leadTimeDays").asInt()).isEqualTo(3);
        assertThat(read.at("/catalog/0/notes").asText()).isEqualTo("Con técnico");
    }

    @Test
    @DisplayName("El listado filtra por especialidad y ciudad, y un proveedor de baja sigue en el directorio")
    void busquedaYBaja() throws Exception {
        String city = "Ciudad " + UUID.randomUUID();
        String active = supplier("Activo", "SECURITY", city);
        String inactive = supplier("De baja", "SECURITY", city);
        assertThat(expect(mine(patch(BASE + "/" + inactive + "/deactivate")), 200).get("active").asBoolean()).isFalse();

        assertThat(expect(mine(get(BASE).param("city", city)), 200).findValuesAsText("id")).contains(active, inactive);
        assertThat(expect(mine(get(BASE).param("category", "SECURITY").param("city", city.toUpperCase())), 200).findValuesAsText("name"))
                .containsExactly("Activo", "De baja");
        assertThat(expect(mine(get(BASE).param("city", city).param("activeOnly", "true")), 200).findValuesAsText("name")).containsExactly("Activo");
        JsonNode second = expect(mine(get(BASE).param("city", city).param("page", "1").param("size", "1")), 200);
        assertThat(second.get("total").asInt()).isEqualTo(2);
        assertThat(second.get("content").findValuesAsText("name")).containsExactly("De baja");
        assertThat(expect(mine(get(BASE).param("category", "CATERING").param("city", city)), 200).findValuesAsText("id")).isEmpty();
    }

    @Test
    @DisplayName("Un proveedor de otra promotora no existe: ni se lee, ni se cambia, ni sale en su directorio")
    void ajeno() throws Exception {
        String url = BASE + "/" + supplier("Propio", "SOUND", "Girona");
        for (MockHttpServletRequestBuilder request : List.of(get(url), patch(url + "/deactivate"),
                post(url + "/catalog-items").contentType(MediaType.APPLICATION_JSON).content(price("SOUND", "Altavoz", "10", "EUR")))) {
            assertThat(expect(request.with(promoter(OTHER)), 404).get("code").asText()).isEqualTo("SUPPLIER_NOT_FOUND");
        }
        assertThat(expect(get(BASE).with(promoter(OTHER)), 200).findValuesAsText("name")).doesNotContain("Propio");
        assertThat(expect(mine(get(BASE + "/" + UUID.randomUUID())), 404).get("code").asText()).isEqualTo("SUPPLIER_NOT_FOUND");
        assertThat(expect(mine(get(url)), 200).get("active").asBoolean()).isTrue();
    }

    @Test
    @DisplayName("El catálogo conserva el orden en que se añadieron los precios, también si dos llegan a la vez")
    void ordenDelCatalogo() throws Exception {
        String url = BASE + "/" + supplier("Orden", "SOUND", "Girona");
        for (String name : List.of("Zeta", "Alfa", "Mu")) expect(send(post(url + "/catalog-items"), price("SOUND", name, "10", "EUR")), 201);
        assertThat(expect(mine(get(url)), 200).get("catalog").findValuesAsText("itemName")).containsExactly("Zeta", "Alfa", "Mu");

        Callable<Integer> adding = statusOf(send(post(url + "/catalog-items"), price("SOUND", "Doble", "10", "EUR")));
        Callable<Integer> too = statusOf(send(post(url + "/catalog-items"), price("SOUND", "Doble", "10", "EUR")));
        assertThat(Concurrently.run(List.of(adding, too))).containsOnly(201);
        assertThat(expect(mine(get(url)), 200).get("catalog")).hasSize(5);
    }

    @Test
    @DisplayName("La oferta más barata sale de los activos, en la moneda pedida y en una especialidad suya")
    void ofertaMasBarata() throws Exception {
        UUID promoter = newPromoter();
        String expensive = supplierOf(promoter, "Caro", "SOUND");
        String cheap = supplierOf(promoter, "Barato", "SOUND");
        String inactive = supplierOf(promoter, "De baja", "SOUND");
        String elsewhere = supplierOf(promoter, "Otra especialidad", "CATERING");
        addPrice(promoter, expensive, price("SOUND", "PA", "300", "EUR"));
        String best = addPrice(promoter, cheap, price("SOUND", "PA", "200.10", "EUR"));
        addPrice(promoter, cheap, price("SOUND", "PA en dólares", "1", "USD"));
        addPrice(promoter, inactive, price("SOUND", "PA", "5", "EUR"));
        addPrice(promoter, elsewhere, price("SOUND", "PA", "6", "EUR"));
        expect(patch(BASE + "/" + inactive + "/deactivate").with(promoter(promoter)), 200);

        Map<SupplierCategory, SupplierOfferView> offers = api.findCheapestOffers(promoter, "EUR");
        assertThat(offers).containsOnlyKeys(SupplierCategory.SOUND);
        assertThat(offers.get(SupplierCategory.SOUND)).isEqualTo(
                new SupplierOfferView(UUID.fromString(cheap), "Barato", UUID.fromString(best), "PA", Money.of(new BigDecimal("200.10"), "EUR")));
        assertThat(api.findCheapestOffers(promoter, "GBP")).isEmpty();
    }

    private String supplierOf(UUID promoter, String name, String specialty) throws Exception {
        return expect(post(BASE).with(promoter(promoter)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"%s\",\"specialties\":[\"%s\"]}".formatted(name, specialty)), 201).get("id").asText();
    }

    private String addPrice(UUID promoter, String supplier, String price) throws Exception {
        return expect(post(BASE + "/" + supplier + "/catalog-items").with(promoter(promoter)).contentType(MediaType.APPLICATION_JSON).content(price), 201)
                .get("id").asText();
    }

    private static String price(String category, String name, String amount, String currency) {
        return "{\"category\":\"%s\",\"itemName\":\"%s\",\"unitPriceAmount\":%s,\"unitPriceCurrency\":\"%s\",\"pricingUnit\":\"FLAT\"}"
                .formatted(category, name, amount, currency);
    }

    private String supplier(String name, String specialty, String city) throws Exception {
        return expect(send(post(BASE), "{\"name\":\"%s\",\"specialties\":[\"%s\"],\"serviceCity\":\"%s\"}".formatted(name, specialty, city)), 201)
                .get("id").asText();
    }

    private static MockHttpServletRequestBuilder mine(MockHttpServletRequestBuilder request) {
        return request.with(promoter(PROMOTER));
    }

    private static MockHttpServletRequestBuilder send(MockHttpServletRequestBuilder request, String body) {
        return mine(request).contentType(MediaType.APPLICATION_JSON).content(body);
    }
}
