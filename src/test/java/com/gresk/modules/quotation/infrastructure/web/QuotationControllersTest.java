package com.gresk.modules.quotation.infrastructure.web;

import com.gresk.modules.quotation.application.dto.SupplierSuggestion;
import com.gresk.modules.quotation.application.port.in.AssignSupplierUseCase;
import com.gresk.modules.quotation.application.port.in.ConfirmEventQuoteUseCase;
import com.gresk.modules.quotation.application.port.in.GenerateEventQuoteUseCase;
import com.gresk.modules.quotation.application.port.in.GetEventQuoteUseCase;
import com.gresk.modules.quotation.application.port.in.ListSupplierUsageUseCase;
import com.gresk.modules.quotation.application.port.in.SuggestSuppliersUseCase;
import com.gresk.modules.quotation.application.port.in.SummarizeSupplierUsageUseCase;
import com.gresk.modules.quotation.domain.exception.EventQuoteNotFoundException;
import com.gresk.modules.quotation.domain.exception.QuoteCurrencyMismatchException;
import com.gresk.modules.quotation.domain.model.EventQuote;
import com.gresk.modules.quotation.domain.model.SupplierUsageSummary;
import com.gresk.modules.quotation.infrastructure.web.mapper.QuotationWebMapper;
import com.gresk.modules.supplier.api.SupplierOfferView;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.EventId;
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
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({QuotationController.class, SupplierUsageController.class, QuotationWebMapper.class, SecurityContextService.class})
class QuotationControllersTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID EVENT = UUID.randomUUID();
    private static final String URL = "/api/v1/events/" + EVENT + "/quote";

    @Autowired private MockMvc mvc;
    @MockitoBean private GenerateEventQuoteUseCase generate;
    @MockitoBean private GetEventQuoteUseCase getQuote;
    @MockitoBean private SuggestSuppliersUseCase suggest;
    @MockitoBean private AssignSupplierUseCase assign;
    @MockitoBean private ConfirmEventQuoteUseCase confirm;
    @MockitoBean private SummarizeSupplierUsageUseCase summarize;
    @MockitoBean private ListSupplierUsageUseCase list;

    @Test
    void cotizar_devuelve201ConSuDireccion() throws Exception {
        when(generate.execute(EVENT, PROMOTER, "EUR")).thenReturn(EventQuote.create(new EventId(EVENT), PromoterId.of(PROMOTER), "EUR", List.of()));
        mvc.perform(post(URL).with(promoter(PROMOTER)).contentType(MediaType.APPLICATION_JSON).content("{\"currency\":\"EUR\"}"))
                .andExpect(status().isCreated()).andExpect(header().string("Location", URL))
                .andExpect(jsonPath("$.status").value("DRAFT")).andExpect(jsonPath("$.totalEstimatedCost").value(0.0));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"currency\":\"eur\"}", "{\"currency\":\"€\"}", "{\"currency\":\"\"}"})
    void cotizar_sinMonedaValida_devuelve400(String body) throws Exception {
        mvc.perform(post(URL).with(promoter(PROMOTER)).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
        verifyNoInteractions(generate);
    }

    @Test
    void ajena_devuelve404() throws Exception {
        when(getQuote.execute(EVENT, PROMOTER)).thenThrow(new EventQuoteNotFoundException(EVENT));
        mvc.perform(get(URL).with(promoter(PROMOTER))).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("QUOTE_NOT_FOUND"));
    }

    @Test
    void asignar_validaElCuerpoYExplicaLaMoneda() throws Exception {
        String line = URL + "/lines/" + UUID.randomUUID() + "/supplier";
        mvc.perform(post(line).with(promoter(PROMOTER)).contentType(MediaType.APPLICATION_JSON).content("{\"supplierId\":\"" + EVENT + "\"}"))
                .andExpect(status().isBadRequest());
        when(assign.execute(eq(EVENT), eq(PROMOTER), any(), any(), any())).thenThrow(new QuoteCurrencyMismatchException("EUR", "USD"));
        mvc.perform(post(line).with(promoter(PROMOTER)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"supplierId\":\"" + EVENT + "\",\"catalogItemId\":\"" + EVENT + "\"}"))
                .andExpect(status().isUnprocessableEntity()).andExpect(jsonPath("$.detail").value("La cotización está en EUR y este precio en USD."));
    }

    @Test
    void sugerencias_dicenQuienYACuanto() throws Exception {
        UUID line = UUID.randomUUID();
        when(suggest.execute(EVENT, PROMOTER)).thenReturn(List.of(new SupplierSuggestion(line,
                new SupplierOfferView(EVENT, "Sonido Uno", UUID.randomUUID(), "PA", Money.of(new BigDecimal("20.5"), "EUR")))));
        mvc.perform(get(URL + "/suggestions").with(promoter(PROMOTER))).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].lineId").value(line.toString())).andExpect(jsonPath("$[0].supplierName").value("Sonido Uno"))
                .andExpect(jsonPath("$[0].itemName").value("PA")).andExpect(jsonPath("$[0].unitCostAmount").value(20.5));
    }

    @Test
    void uso_vaPaginadoYConUnTotalPorMoneda() throws Exception {
        PageQuery page = new PageQuery(0, 100);
        when(summarize.execute(PROMOTER, page)).thenReturn(new PageResult<>(List.of(new SupplierUsageSummary(EVENT, 2,
                List.of(Money.of(new BigDecimal("20.5"), "EUR"), Money.of(BigDecimal.ONE, "USD")), null, "Bolo")), page, 1));
        mvc.perform(get("/api/v1/suppliers/usage-summary?size=500").with(promoter(PROMOTER))).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].totals[0].amount").value(20.5)).andExpect(jsonPath("$.content[0].totals[1].currency").value("USD"));
    }

    @Test
    void soloPromotoras() throws Exception {
        mvc.perform(get(URL).with(fan(PROMOTER))).andExpect(status().isForbidden());
        mvc.perform(post(URL + "/confirm").with(fan(PROMOTER))).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/suppliers/" + EVENT + "/usage").with(fan(PROMOTER))).andExpect(status().isForbidden());
        mvc.perform(get(URL)).andExpect(status().isUnauthorized());
        verifyNoInteractions(getQuote, confirm, list);
    }
}
