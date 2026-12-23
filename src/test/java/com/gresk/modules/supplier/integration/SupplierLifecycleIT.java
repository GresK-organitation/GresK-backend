package com.gresk.modules.supplier.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.support.CommunityIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.UUID;

import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** El directorio de proveedores de una promotora, por HTTP y contra PostgreSQL. */
class SupplierLifecycleIT extends CommunityIntegrationTest {

    private static final String BASE = "/api/v1/suppliers";
    private static final UUID OTHER = UUID.fromString("11111111-1111-1111-1111-111111111102");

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

        assertThat(expect(mine(get(BASE)), 200).findValuesAsText("id")).contains(active, inactive);
        assertThat(expect(mine(get(BASE).param("category", "SECURITY").param("city", city.toUpperCase())), 200).findValuesAsText("id"))
                .containsExactly(active);
        assertThat(expect(mine(get(BASE).param("category", "CATERING").param("city", city)), 200).findValuesAsText("id")).isEmpty();
    }

    @Test
    @DisplayName("Un proveedor de otra promotora no se puede cambiar")
    void ajeno() throws Exception {
        String url = BASE + "/" + supplier("Propio", "SOUND", "Girona");
        assertThat(expect(patch(url + "/deactivate").with(promoter(OTHER)), 403).get("code").asText()).isEqualTo("SUPPLIER_NOT_OWNED");
        assertThat(expect(get(BASE).with(promoter(OTHER)), 200).findValuesAsText("name")).doesNotContain("Propio");
        assertThat(expect(mine(get(BASE + "/" + UUID.randomUUID())), 404).get("code").asText()).isEqualTo("SUPPLIER_NOT_FOUND");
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
