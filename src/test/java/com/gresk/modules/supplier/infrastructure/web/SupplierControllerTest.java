package com.gresk.modules.supplier.infrastructure.web;

import com.gresk.modules.supplier.api.SupplierCategory;
import com.gresk.modules.supplier.application.port.in.AddCatalogItemUseCase;
import com.gresk.modules.supplier.application.port.in.DeactivateSupplierUseCase;
import com.gresk.modules.supplier.application.port.in.GetSupplierUseCase;
import com.gresk.modules.supplier.application.port.in.RegisterSupplierUseCase;
import com.gresk.modules.supplier.application.port.in.SearchSuppliersUseCase;
import com.gresk.modules.supplier.domain.exception.SupplierNotFoundException;
import com.gresk.modules.supplier.domain.model.CatalogItem;
import com.gresk.modules.supplier.domain.model.Supplier;
import com.gresk.modules.supplier.domain.model.SupplierFilter;
import com.gresk.modules.supplier.domain.model.valueobject.CatalogItemDetails;
import com.gresk.modules.supplier.domain.model.valueobject.PricingUnit;
import com.gresk.modules.supplier.domain.model.valueobject.SupplierContact;
import com.gresk.modules.supplier.infrastructure.web.mapper.SupplierWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({SupplierController.class, SupplierWebMapper.class, SecurityContextService.class})
class SupplierControllerTest {

    private static final String BASE = "/api/v1/suppliers";
    private static final UUID PROMOTER = UUID.randomUUID();
    private static final String PRICE = """
            {"category":"SOUND","itemName":"PA","unitPriceAmount":350.50,"unitPriceCurrency":"EUR","pricingUnit":"PER_DAY"}""";

    @Autowired private MockMvc mvc;
    @MockitoBean private RegisterSupplierUseCase register;
    @MockitoBean private GetSupplierUseCase getSupplier;
    @MockitoBean private SearchSuppliersUseCase search;
    @MockitoBean private AddCatalogItemUseCase addItem;
    @MockitoBean private DeactivateSupplierUseCase deactivate;

    private final Supplier supplier = Supplier.create(PromoterId.of(PROMOTER), "Norte", Set.of(SupplierCategory.SOUND),
            new SupplierContact(null, null, "600"), "Girona");

    @Test
    void crear_devuelve201ConSuDireccion() throws Exception {
        when(register.execute(eq(PROMOTER), any())).thenReturn(supplier);
        mvc.perform(post(BASE).with(promoter(PROMOTER)).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Norte\",\"contactPhone\":\"600\"}"))
                .andExpect(status().isCreated()).andExpect(header().string("Location", BASE + "/" + supplier.getId()))
                .andExpect(jsonPath("$.contactPhone").value("600")).andExpect(jsonPath("$.specialties[0]").value("SOUND"));
    }

    @Test
    void anadirPrecio_devuelve201ConElPrecio() throws Exception {
        CatalogItem item = new CatalogItem(UUID.randomUUID(), new CatalogItemDetails(SupplierCategory.SOUND, "PA",
                Money.of(new BigDecimal("350.5"), "EUR"), PricingUnit.PER_DAY, null, null), true);
        when(addItem.execute(eq(supplier.getId().value()), eq(PROMOTER), any())).thenReturn(item);
        mvc.perform(post(BASE + "/" + supplier.getId() + "/catalog-items").with(promoter(PROMOTER)).contentType(MediaType.APPLICATION_JSON).content(PRICE))
                .andExpect(status().isCreated()).andExpect(header().string("Location", BASE + "/" + supplier.getId()))
                .andExpect(jsonPath("$.id").value(item.id().toString())).andExpect(jsonPath("$.unitPriceAmount").value(350.5));
    }

    @Test
    void listado_filtraYRecortaLaPagina() throws Exception {
        PageQuery largest = new PageQuery(0, 100);
        when(search.execute(PROMOTER, new SupplierFilter(SupplierCategory.SOUND, "Girona", true), largest))
                .thenReturn(new PageResult<>(List.of(supplier), largest, 1));
        mvc.perform(get(BASE + "?category=SOUND&city=Girona&activeOnly=true&size=5000").with(promoter(PROMOTER)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].name").value("Norte")).andExpect(jsonPath("$.size").value(100));
        mvc.perform(get(BASE + "?category=NOPE").with(promoter(PROMOTER))).andExpect(status().isBadRequest());
    }

    @Test
    void ajeno_devuelve404() throws Exception {
        UUID id = UUID.randomUUID();
        when(getSupplier.execute(id, PROMOTER)).thenThrow(new SupplierNotFoundException(id));
        mvc.perform(get(BASE + "/" + id).with(promoter(PROMOTER))).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("SUPPLIER_NOT_FOUND"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"category\":\"SOUND\",\"itemName\":\"PA\",\"unitPriceAmount\":0,\"unitPriceCurrency\":\"EUR\",\"pricingUnit\":\"FLAT\"}",
            "{\"category\":\"SOUND\",\"itemName\":\"PA\",\"unitPriceAmount\":1.005,\"unitPriceCurrency\":\"EUR\",\"pricingUnit\":\"FLAT\"}",
            "{\"category\":\"SOUND\",\"itemName\":\"PA\",\"unitPriceAmount\":1,\"unitPriceCurrency\":\"eur\",\"pricingUnit\":\"FLAT\"}",
            "{\"category\":\"SOUND\",\"itemName\":\" \",\"unitPriceAmount\":1,\"unitPriceCurrency\":\"EUR\",\"pricingUnit\":\"FLAT\"}",
            "{\"category\":\"NOPE\",\"itemName\":\"PA\",\"unitPriceAmount\":1,\"unitPriceCurrency\":\"EUR\",\"pricingUnit\":\"FLAT\"}",
            "{}"})
    void precioNoValido_devuelve400(String body) throws Exception {
        mvc.perform(post(BASE + "/" + UUID.randomUUID() + "/catalog-items").with(promoter(PROMOTER)).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(addItem);
    }

    @Test
    void soloPromotoras() throws Exception {
        mvc.perform(post(BASE).with(promoter(PROMOTER)).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\"}")).andExpect(status().isBadRequest());
        mvc.perform(get(BASE).with(fan(UUID.randomUUID()))).andExpect(status().isForbidden());
        mvc.perform(patch(BASE + "/" + UUID.randomUUID() + "/deactivate").with(fan(UUID.randomUUID()))).andExpect(status().isForbidden());
        mvc.perform(get(BASE)).andExpect(status().isUnauthorized());
        verifyNoInteractions(register, search, deactivate);
    }
}
