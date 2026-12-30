package com.gresk.modules.finance.infrastructure.web;

import com.gresk.modules.finance.api.WithholdingKind;
import com.gresk.modules.finance.application.dto.InvoicePdf;
import com.gresk.modules.finance.application.port.in.AddCostLineUseCase;
import com.gresk.modules.finance.application.port.in.ApproveSettlementUseCase;
import com.gresk.modules.finance.application.port.in.CalculateSettlementUseCase;
import com.gresk.modules.finance.application.port.in.CalculateWithholdingUseCase;
import com.gresk.modules.finance.application.port.in.CancelInstallmentUseCase;
import com.gresk.modules.finance.application.port.in.CorrectSettlementUseCase;
import com.gresk.modules.finance.application.port.in.CreateEventFinancialPlanUseCase;
import com.gresk.modules.finance.application.port.in.CreateSettlementAgreementUseCase;
import com.gresk.modules.finance.application.port.in.DisputeSupplierInvoiceUseCase;
import com.gresk.modules.finance.application.port.in.GenerateInvoicePdfUseCase;
import com.gresk.modules.finance.application.port.in.GetEventFinancialPlanUseCase;
import com.gresk.modules.finance.application.port.in.GetProfitAndLossUseCase;
import com.gresk.modules.finance.application.port.in.GetSettlementUseCase;
import com.gresk.modules.finance.application.port.in.IssueInvoiceUseCase;
import com.gresk.modules.finance.application.port.in.ListContractInstallmentsUseCase;
import com.gresk.modules.finance.application.port.in.ListEventInvoicesUseCase;
import com.gresk.modules.finance.application.port.in.ListEventSupplierInvoicesUseCase;
import com.gresk.modules.finance.application.port.in.ListSettlementsUseCase;
import com.gresk.modules.finance.application.port.in.MarkInvoicePaidUseCase;
import com.gresk.modules.finance.application.port.in.MarkSupplierInvoicePaidUseCase;
import com.gresk.modules.finance.application.port.in.PayInstallmentUseCase;
import com.gresk.modules.finance.application.port.in.RectifyInvoiceUseCase;
import com.gresk.modules.finance.application.port.in.RegisterSupplierInvoiceUseCase;
import com.gresk.modules.finance.application.port.in.RemoveCostLineUseCase;
import com.gresk.modules.finance.application.port.in.ScheduleDepositUseCase;
import com.gresk.modules.finance.application.port.in.UpdateCostLineUseCase;
import com.gresk.modules.finance.application.port.in.ValidateSupplierInvoiceUseCase;
import com.gresk.modules.finance.application.port.in.VoidSettlementAgreementUseCase;
import com.gresk.modules.finance.application.port.in.VoidSettlementUseCase;
import com.gresk.modules.finance.domain.exception.InvoiceDateOutOfOrderException;
import com.gresk.modules.finance.domain.model.Invoice;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceLine;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceNumber;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceParty;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceSeries;
import com.gresk.modules.finance.domain.model.valueobject.Withholding;
import com.gresk.modules.finance.infrastructure.web.mapper.ArtistPaymentWebMapper;
import com.gresk.modules.finance.infrastructure.web.mapper.BudgetWebMapper;
import com.gresk.modules.finance.infrastructure.web.mapper.InvoiceWebMapper;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({EventFinancialPlanController.class, InvoiceController.class, PaymentInstallmentController.class, SettlementController.class,
        SupplierInvoiceController.class, BudgetWebMapper.class, InvoiceWebMapper.class, ArtistPaymentWebMapper.class, SecurityContextService.class})
class FinanceControllersTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID ID = UUID.randomUUID();
    private static final String BASE = "/api/v1/finance";
    private static final String INVOICE = """
            {"linkedEventId":"%s","recipientName":"Marca SA","recipientTaxId":"A00000000","recipientAddress":"Calle 1","recipientCountry":"ES",
             "lines":[{"description":"Patrocinio","quantity":1,"unitPriceAmount":100,"taxRatePercentage":21}],"issueDate":"2026-03-01","dueDate":"2026-03-31"}"""
            .formatted(ID);

    @Autowired private MockMvc mvc;
    @MockitoBean private CreateEventFinancialPlanUseCase createPlan;
    @MockitoBean private GetEventFinancialPlanUseCase getPlan;
    @MockitoBean private AddCostLineUseCase addCostLine;
    @MockitoBean private UpdateCostLineUseCase updateCostLine;
    @MockitoBean private RemoveCostLineUseCase removeCostLine;
    @MockitoBean private GetProfitAndLossUseCase getProfitAndLoss;
    @MockitoBean private IssueInvoiceUseCase issueInvoice;
    @MockitoBean private RectifyInvoiceUseCase rectifyInvoice;
    @MockitoBean private MarkInvoicePaidUseCase markInvoicePaid;
    @MockitoBean private GenerateInvoicePdfUseCase generatePdf;
    @MockitoBean private ListEventInvoicesUseCase listInvoices;
    @MockitoBean private ScheduleDepositUseCase scheduleDeposit;
    @MockitoBean private PayInstallmentUseCase payInstallment;
    @MockitoBean private CancelInstallmentUseCase cancelInstallment;
    @MockitoBean private ListContractInstallmentsUseCase listInstallments;
    @MockitoBean private CalculateWithholdingUseCase calculateWithholding;
    @MockitoBean private CreateSettlementAgreementUseCase createAgreement;
    @MockitoBean private VoidSettlementAgreementUseCase voidAgreement;
    @MockitoBean private CalculateSettlementUseCase calculateSettlement;
    @MockitoBean private ApproveSettlementUseCase approveSettlement;
    @MockitoBean private VoidSettlementUseCase voidSettlement;
    @MockitoBean private CorrectSettlementUseCase correctSettlement;
    @MockitoBean private GetSettlementUseCase getSettlement;
    @MockitoBean private ListSettlementsUseCase listSettlements;
    @MockitoBean private RegisterSupplierInvoiceUseCase registerSupplierInvoice;
    @MockitoBean private ValidateSupplierInvoiceUseCase validateSupplierInvoice;
    @MockitoBean private DisputeSupplierInvoiceUseCase disputeSupplierInvoice;
    @MockitoBean private MarkSupplierInvoicePaidUseCase markSupplierInvoicePaid;
    @MockitoBean private ListEventSupplierInvoicesUseCase listSupplierInvoices;

    @ParameterizedTest(name = "{0} {1} {2}")
    @CsvSource(delimiter = '|', quoteCharacter = '`', textBlock = """
            POST | /events/{id}/plan                | {"deviationThresholdPercentage":101}
            POST | /plans/{id}/cost-lines           | {}
            POST | /plans/{id}/cost-lines           | {"category":"FIXED","subcategory":"OTHER","budgetedAmount":-1}
            POST | /plans/{id}/cost-lines           | {"category":"FIXED","subcategory":"OTHER","budgetedAmount":1.005}
            PUT  | /plans/{id}/cost-lines/{id}      | {"category":"FIXED","subcategory":"OTHER","budgetedAmount":1,"currency":"eur"}
            POST | /invoices                        | {}
            POST | /invoices/{id}/rectify           | {"reason":" "}
            POST | /installments/deposits           | {"linkedContractId":"{id}","amount":0,"dueDate":"2026-01-01"}
            POST | /installments/{id}/pay           | {"paymentMethod":"Transferencia"}
            POST | /installments/{id}/pay           | {"paidDate":"2026-01-01","paymentMethod":"T","withholdingRatePercentage":101}
            POST | /installments/withholding/calculate | {"taxBaseAmount":100}
            POST | /settlements/agreements          | {"linkedContractId":"{id}"}
            POST | /settlements/agreements/{id}/calculate | {"ticketingCommission":-1}
            POST | /settlements/{id}/correct        | {"artistPercentage":70}
            POST | /supplier-invoices               | {"linkedEventId":"{id}","linkedCostLineId":"{id}","supplierName":"S","amount":1}
            POST | /supplier-invoices               | {"linkedEventId":"no","linkedCostLineId":"{id}","supplierName":"S","amount":1,"taxAmount":0}
            """)
    void datosNoValidos_devuelven400SinTocarNada(String method, String path, String body) throws Exception {
        mvc.perform(json(request(HttpMethod.valueOf(method), BASE + path.replace("{id}", ID.toString())), body.replace("{id}", ID.toString())))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(createPlan, addCostLine, updateCostLine, issueInvoice, rectifyInvoice, scheduleDeposit, payInstallment, calculateWithholding,
                createAgreement, calculateSettlement, correctSettlement, registerSupplierInvoice);
    }

    @Test
    void emitir_devuelve201ConLaFacturaCompleta() throws Exception {
        when(issueInvoice.execute(any())).thenReturn(invoice());
        mvc.perform(json(post(BASE + "/invoices"), INVOICE)).andExpect(status().isCreated())
                .andExpect(header().string("Location", BASE + "/invoices/events/" + ID)).andExpect(jsonPath("$.invoiceNumber").value("INV-2026-007"))
                .andExpect(jsonPath("$.issuer.taxId").value("B00000000")).andExpect(jsonPath("$.recipient.address").value("Calle 1"))
                .andExpect(jsonPath("$.taxes[0].amount").value(21.0)).andExpect(jsonPath("$.total").value(121.0))
                .andExpect(jsonPath("$.rectification").doesNotExist());
    }

    @Test
    void pdf_llevaElNumeroEnElNombre() throws Exception {
        when(generatePdf.execute(ID, PROMOTER)).thenReturn(new InvoicePdf("INV-2026-007", new byte[]{1}));
        mvc.perform(get(BASE + "/invoices/" + ID + "/pdf").with(promoter(PROMOTER))).andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/pdf"))
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"INV-2026-007.pdf\""));
    }

    @Test
    void errores_conSuCodigoYEnEspanol() throws Exception {
        when(issueInvoice.execute(any())).thenThrow(new InvoiceDateOutOfOrderException(LocalDate.of(2026, 3, 2)));
        mvc.perform(json(post(BASE + "/invoices"), INVOICE)).andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("INVOICE_DATE_OUT_OF_ORDER"))
                .andExpect(jsonPath("$.detail").value("Ya hay una factura con fecha 02/03/2026: la nueva no puede ser anterior."));
    }

    @Test
    void retencion_dicePorSeparadoLoRetenidoYLoQueCobra() throws Exception {
        when(calculateWithholding.execute(any())).thenReturn(Withholding.of(Money.of(new BigDecimal("1000"), "EUR"), WithholdingKind.IRPF_DOMESTIC, null, null));
        mvc.perform(json(post(BASE + "/installments/withholding/calculate"), "{\"taxBaseAmount\":1000,\"withholdingKind\":\"IRPF_DOMESTIC\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.withheldAmount").value(150.0)).andExpect(jsonPath("$.netAmount").value(850.0));
    }

    @Test
    void soloParaPromotoras() throws Exception {
        mvc.perform(get(BASE + "/settlements").with(fan(PROMOTER))).andExpect(status().isForbidden());
        mvc.perform(get(BASE + "/settlements")).andExpect(status().isUnauthorized());
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.with(promoter(PROMOTER)).contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private static Invoice invoice() {
        LocalDate date = LocalDate.of(2026, 3, 1);
        return Invoice.issue(PromoterId.of(PROMOTER), new EventId(ID), new InvoiceNumber(InvoiceSeries.SALES, 2026, 7),
                new InvoiceParty("Promotora SL", "B00000000", "Calle 2", "ES", null), new InvoiceParty("Marca SA", "A00000000", "Calle 1", "ES", null), "EUR",
                List.of(new InvoiceLine("Patrocinio", 1, Money.of(new BigDecimal("100"), "EUR"), new BigDecimal("21"))), date, date.plusDays(30));
    }
}
