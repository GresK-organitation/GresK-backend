package com.gresk.modules.expense.infrastructure.web;

import com.gresk.modules.expense.application.command.ExpenseCommand;
import com.gresk.modules.expense.application.port.in.ApproveExpenseUseCase;
import com.gresk.modules.expense.application.port.in.AttachExpenseDocumentUseCase;
import com.gresk.modules.expense.application.port.in.CloseProductionUseCase;
import com.gresk.modules.expense.application.port.in.CreateExpenseUseCase;
import com.gresk.modules.expense.application.port.in.DeleteExpenseUseCase;
import com.gresk.modules.expense.application.port.in.GetExpenseDocumentUrlUseCase;
import com.gresk.modules.expense.application.port.in.GetExpenseRegisterUseCase;
import com.gresk.modules.expense.application.port.in.ImportPlannedCostsUseCase;
import com.gresk.modules.expense.application.port.in.ListExpenseRegistersUseCase;
import com.gresk.modules.expense.application.port.in.PayExpensesUseCase;
import com.gresk.modules.expense.application.port.in.ReopenExpenseUseCase;
import com.gresk.modules.expense.application.port.in.UpdateExpenseUseCase;
import com.gresk.modules.expense.domain.exception.ExpenseNotFoundException;
import com.gresk.modules.expense.domain.exception.ExpenseRuleException;
import com.gresk.modules.expense.domain.exception.InvalidExpenseException;
import com.gresk.modules.expense.domain.model.ExpenseId;
import com.gresk.modules.expense.domain.model.valueobject.ArtistFee;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseRegister;
import com.gresk.modules.expense.domain.model.valueobject.Production;
import com.gresk.modules.expense.domain.service.ExpenseCalculator;
import com.gresk.modules.expense.infrastructure.web.mapper.ExpenseWebMapper;
import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({ExpenseController.class, ExpenseDocumentController.class, ProductionClosingController.class, ExpenseWebMapper.class,
        SecurityContextService.class})
class ExpenseControllersTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID SHOW = UUID.randomUUID();
    private static final UUID ID = UUID.randomUUID();
    private static final String BASE = "/api/v1/shows/" + SHOW;
    private static final String EXPENSE = "{\"category\":\"OTHER\",\"beneficiary\":\"Sala\",\"actualAmount\":10}";

    @Autowired private MockMvc mvc;
    @MockitoBean private GetExpenseRegisterUseCase getExpenseRegister;
    @MockitoBean private ListExpenseRegistersUseCase listExpenseRegisters;
    @MockitoBean private CreateExpenseUseCase createExpense;
    @MockitoBean private UpdateExpenseUseCase updateExpense;
    @MockitoBean private DeleteExpenseUseCase deleteExpense;
    @MockitoBean private ApproveExpenseUseCase approveExpense;
    @MockitoBean private ReopenExpenseUseCase reopenExpense;
    @MockitoBean private PayExpensesUseCase payExpenses;
    @MockitoBean private ImportPlannedCostsUseCase importPlannedCosts;
    @MockitoBean private AttachExpenseDocumentUseCase attachExpenseDocument;
    @MockitoBean private GetExpenseDocumentUrlUseCase getExpenseDocumentUrl;
    @MockitoBean private CloseProductionUseCase closeProduction;

    @BeforeEach
    void unRegistroConUnArtista() {
        ArtistFee.Settlement settlement = new ArtistFee.Settlement(UUID.randomUUID(), "APPROVED", "FLAT_FEE", BigDecimal.TEN, BigDecimal.TEN, null,
                BigDecimal.TEN);
        ArtistFee fee = new ArtistFee(ID, SHOW, "C-1", "SIGNED", true, "Banda", BigDecimal.TEN, null, null, true, settlement,
                List.of(new ArtistFee.Installment(UUID.randomUUID(), "BALANCE", null, BigDecimal.TEN, LocalDate.EPOCH, "PENDING", null, null)));
        Production production = new Production(SHOW, "Bolo", "LIQUIDADO", Instant.EPOCH, null, 3, 2, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.ZERO, "EUR",
                new Production.Closing(2, BigDecimal.TEN, BigDecimal.ONE, BigDecimal.TWO, Instant.EPOCH));
        ExpenseRegister register = ExpenseRegister.of(production, List.of(ExpenseCalculator.line(fee, null, null, LocalDate.EPOCH)));
        when(getExpenseRegister.execute(SHOW, PROMOTER)).thenReturn(register);
        when(listExpenseRegisters.execute(PROMOTER)).thenReturn(List.of(register));
    }

    /** El contrato con el frontend: si falla, hay que cambiar también {@code lib/api/expenses.ts}. */
    @Test
    void registro_conTodosSusCampos() throws Exception {
        mvc.perform(get(BASE + "/expenses").with(promoter(PROMOTER))).andExpect(status().isOk())
                .andExpect(jsonPath("$.production.ticketsUsed").value(2)).andExpect(jsonPath("$.production.closing.net").value(2))
                .andExpect(jsonPath("$.totals.toReview").value(0)).andExpect(jsonPath("$.expenses[0].fromContract").value(true))
                .andExpect(jsonPath("$.expenses[0].nextPayment.label").value("Saldo"))
                .andExpect(jsonPath("$.expenses[0].contract.reference").value("C-1"))
                .andExpect(jsonPath("$.expenses[0].contract.settlement.payable").value(10))
                .andExpect(jsonPath("$.expenses[0].contract.installments[0].purpose").value("BALANCE"))
                .andExpect(jsonPath("$.closingBlockers").isEmpty());
        mvc.perform(get("/api/v1/expenses/summary").with(promoter(PROMOTER))).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].open[0].id").value(ID.toString()));
    }

    @Test
    void crear_devuelve201ConElRegistro() throws Exception {
        when(createExpense.execute(eq(SHOW), eq(PROMOTER), any())).thenReturn(new ExpenseId(ID));
        mvc.perform(json(post(BASE + "/expenses"), EXPENSE)).andExpect(status().isCreated()).andExpect(header().string("Location", BASE + "/expenses"))
                .andExpect(jsonPath("$.id").value(ID.toString())).andExpect(jsonPath("$.register.production.name").value("Bolo"));
        verify(createExpense).execute(SHOW, PROMOTER, new ExpenseCommand(CostSubcategory.OTHER, "Sala", null, null, null, BigDecimal.TEN, null, null, null,
                null, null, null, null, false));
    }

    @Test
    void cadaCambio_devuelveElRegistro() throws Exception {
        String expense = BASE + "/expenses/" + ID;
        mvc.perform(json(put(expense), EXPENSE)).andExpect(status().isOk()).andExpect(jsonPath("$.totals").exists());
        mvc.perform(delete(expense).with(promoter(PROMOTER))).andExpect(status().isOk()).andExpect(jsonPath("$.totals").exists());
        for (String action : List.of("/expenses/" + ID + "/approve", "/expenses/" + ID + "/reopen", "/expenses/import-simulator")) {
            mvc.perform(post(BASE + action).with(promoter(PROMOTER))).andExpect(status().isOk()).andExpect(jsonPath("$.totals").exists());
        }
        mvc.perform(json(post(BASE + "/expenses/pay"), "{\"ids\":[\"" + ID + "\"]}")).andExpect(status().isOk());
        mvc.perform(json(post(BASE + "/close"), "{\"attendance\":2,\"revenue\":10}")).andExpect(status().isOk());

        verify(updateExpense).execute(eq(SHOW), eq(ID), eq(PROMOTER), any());
        verify(deleteExpense).execute(SHOW, ID, PROMOTER);
        verify(approveExpense).execute(SHOW, ID, PROMOTER);
        verify(reopenExpense).execute(SHOW, ID, PROMOTER);
        verify(importPlannedCosts).execute(SHOW, PROMOTER);
        verify(payExpenses).execute(eq(SHOW), eq(PROMOTER), argThat(command -> command.expenseIds().equals(List.of(ID))));
        verify(closeProduction).execute(SHOW, PROMOTER, 2, BigDecimal.TEN);
    }

    @Test
    void factura_seSubeYSeDescarga() throws Exception {
        when(getExpenseDocumentUrl.execute(SHOW, ID, PROMOTER)).thenReturn("https://s3");
        String document = BASE + "/expenses/" + ID + "/document";
        mvc.perform(multipart(document).file(new MockMultipartFile("file", "f.pdf", "application/pdf", new byte[]{1})).with(promoter(PROMOTER)))
                .andExpect(status().isOk());
        verify(attachExpenseDocument).execute(eq(SHOW), eq(ID), eq(PROMOTER), argThat(file -> file.filename().equals("f.pdf")));
        mvc.perform(get(document).with(promoter(PROMOTER))).andExpect(status().isOk()).andExpect(jsonPath("$.url").value("https://s3"));
    }

    @Test
    void errores_conSuCodigo() throws Exception {
        when(createExpense.execute(any(), any(), any())).thenThrow(new InvalidExpenseException("Elige el tipo de gasto."));
        mvc.perform(json(post(BASE + "/expenses"), "{}")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_EXPENSE"));
        doThrow(new ExpenseRuleException("No")).when(approveExpense).execute(SHOW, ID, PROMOTER);
        mvc.perform(post(BASE + "/expenses/" + ID + "/approve").with(promoter(PROMOTER))).andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("EXPENSE_RULE"));
        when(getExpenseRegister.execute(SHOW, PROMOTER)).thenThrow(new ExpenseNotFoundException("No encontramos esa producción."));
        mvc.perform(get(BASE + "/expenses").with(promoter(PROMOTER))).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @CsvSource({"GET,/expenses", "POST,/expenses/pay", "POST,/close"})
    void soloParaPromotoras(String method, String path) throws Exception {
        mvc.perform(json(request(HttpMethod.valueOf(method), BASE + path), "{}").with(fan(PROMOTER))).andExpect(status().isForbidden());
        mvc.perform(request(HttpMethod.valueOf(method), BASE + path)).andExpect(status().isUnauthorized());
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.with(promoter(PROMOTER)).contentType(MediaType.APPLICATION_JSON).content(body);
    }
}
