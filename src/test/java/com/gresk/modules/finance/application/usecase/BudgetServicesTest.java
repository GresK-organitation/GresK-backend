package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.modules.finance.api.InvoicedIncome;
import com.gresk.modules.finance.api.InvoicedIncomeApi;
import com.gresk.modules.finance.api.ProductionAccounts;
import com.gresk.modules.finance.api.ProductionCost;
import com.gresk.modules.finance.api.ProductionCostProvider;
import com.gresk.modules.finance.application.command.CostLineCommand;
import com.gresk.modules.finance.application.command.RegisterSupplierInvoiceCommand;
import com.gresk.modules.finance.domain.exception.CostLineInUseException;
import com.gresk.modules.finance.domain.exception.CostLineNotFoundException;
import com.gresk.modules.finance.domain.exception.DuplicateSupplierInvoiceException;
import com.gresk.modules.finance.domain.exception.EventFinancialPlanAlreadyExistsException;
import com.gresk.modules.finance.domain.exception.EventFinancialPlanNotFoundException;
import com.gresk.modules.finance.domain.exception.FinanceCurrencyMismatchException;
import com.gresk.modules.finance.domain.exception.InvalidSupplierInvoiceStatusTransitionException;
import com.gresk.modules.finance.domain.exception.SupplierInvoiceNotFoundException;
import com.gresk.modules.finance.domain.model.EventFinancialPlan;
import com.gresk.modules.finance.domain.model.SupplierInvoice;
import com.gresk.modules.finance.domain.model.SupplierInvoiceStatus;
import com.gresk.modules.finance.domain.model.valueobject.CostLine;
import com.gresk.modules.finance.domain.model.valueobject.CostType;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceParty;
import com.gresk.modules.finance.domain.model.valueobject.ProfitAndLoss;
import com.gresk.modules.ticket.api.TicketApi;
import com.gresk.modules.ticket.api.TicketSalesView;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.exception.NotFoundException;
import com.gresk.shared.domain.valueobject.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BudgetServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID STRANGER = UUID.randomUUID();
    private static final UUID EVENT = UUID.randomUUID();

    private final InMemoryFinance db = new InMemoryFinance();
    private final EventApi events = mock(EventApi.class);
    private final TicketApi tickets = mock(TicketApi.class);
    private final ProductionCostProvider expenses = mock(ProductionCostProvider.class);
    private final InvoicedIncomeApi invoicedIncome = mock(InvoicedIncomeApi.class);
    private final CreateEventFinancialPlanService create = new CreateEventFinancialPlanService(db.plans, events);
    private final AddCostLineService add = new AddCostLineService(db.lookup, db.plans, events);
    private final RemoveCostLineService remove = new RemoveCostLineService(db.lookup, db.plans, db.supplierInvoices);
    private final RegisterSupplierInvoiceService register = new RegisterSupplierInvoiceService(db.plans, db.supplierInvoices, events);
    private final GetProfitAndLossService profitAndLoss = new GetProfitAndLossService(events, new EventEconomics(tickets, expenses, db.plans, invoicedIncome));

    @BeforeEach
    void concierto() {
        EventView event = FinanceFixtures.event(EVENT, PROMOTER, "20", "EUR");
        when(events.getOwned(EVENT, PROMOTER)).thenReturn(event);
        when(events.get(EVENT)).thenReturn(event);
        when(events.getOwned(EVENT, STRANGER)).thenThrow(new NotFoundException("EVENT_NOT_FOUND", "No existe"));
        when(tickets.getSales(List.of(EVENT))).thenReturn(Map.of(EVENT, new TicketSalesView(12, new BigDecimal("210.00"), 2, 0)));
        when(expenses.findAccounts(EVENT, PROMOTER)).thenReturn(Optional.empty());
    }

    @Test
    void presupuesto_unoPorConciertoPropio() {
        EventFinancialPlan plan = create.execute(EVENT, PROMOTER, null);
        assertThat(new GetEventFinancialPlanService(db.plans).execute(EVENT, PROMOTER)).isEqualTo(plan);
        assertThatThrownBy(() -> create.execute(EVENT, PROMOTER, null)).isInstanceOf(EventFinancialPlanAlreadyExistsException.class);
        assertThatThrownBy(() -> create.execute(EVENT, STRANGER, null)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> new GetEventFinancialPlanService(db.plans).execute(EVENT, STRANGER)).isInstanceOf(EventFinancialPlanNotFoundException.class);
    }

    @Test
    void costes_enLaMonedaDelConcierto() {
        UUID plan = create.execute(EVENT, PROMOTER, null).getId().value();
        CostLine line = add.execute(plan, PROMOTER, fixed("100", null));
        assertThat(line.budgetedAmount()).isEqualTo(euros("100"));
        assertThatThrownBy(() -> add.execute(plan, PROMOTER, fixed("100", "USD"))).isInstanceOf(FinanceCurrencyMismatchException.class);
        assertThatThrownBy(() -> add.execute(plan, STRANGER, fixed("100", null))).isInstanceOf(EventFinancialPlanNotFoundException.class);

        CostLine changed = new UpdateCostLineService(db.lookup, db.plans, events).execute(plan, line.id().value(), PROMOTER, fixed("80", "EUR"));
        assertThat(changed.id()).isEqualTo(line.id());
        assertThat(changed.budgetedAmount()).isEqualTo(euros("80"));
    }

    @Test
    void quitarUnCoste_soloSiNoTieneFacturas() {
        UUID plan = create.execute(EVENT, PROMOTER, null).getId().value();
        UUID used = add.execute(plan, PROMOTER, fixed("100", null)).id().value();
        UUID unused = add.execute(plan, PROMOTER, fixed("50", null)).id().value();
        register.execute(invoice(used, "100", null));
        remove.execute(plan, unused, PROMOTER);
        assertThatThrownBy(() -> remove.execute(plan, used, PROMOTER)).isInstanceOf(CostLineInUseException.class);
        assertThatThrownBy(() -> remove.execute(plan, unused, PROMOTER)).isInstanceOf(CostLineNotFoundException.class);
    }

    @Test
    void facturaDeProveedor_elIvaNoCuentaComoDesviacion() {
        UUID plan = create.execute(EVENT, PROMOTER, null).getId().value();
        UUID line = add.execute(plan, PROMOTER, fixed("100", null)).id().value();
        SupplierInvoice invoice = register.execute(invoice(line, "105", null));
        assertThat(invoice.total()).isEqualTo(euros("127.05"));
        assertThat(invoice.getDeviation().percentage()).isEqualTo("5.00");
        assertThat(invoice.getDeviation().exceedsThreshold()).isFalse();
        assertThatThrownBy(() -> register.execute(invoice(line, "105", "USD"))).isInstanceOf(FinanceCurrencyMismatchException.class);
        assertThatThrownBy(() -> register.execute(invoice(UUID.randomUUID(), "105", null))).isInstanceOf(CostLineNotFoundException.class);
    }

    @Test
    void facturaDeProveedorRepetida_avisaSalvoQueSeConfirme() {
        UUID plan = create.execute(EVENT, PROMOTER, null).getId().value();
        UUID line = add.execute(plan, PROMOTER, fixed("100", null)).id().value();
        register.execute(invoice(line, "100", null, "A-1", false));
        assertThatThrownBy(() -> register.execute(invoice(line, "100", null, " a-1", false))).isInstanceOf(DuplicateSupplierInvoiceException.class);
        register.execute(invoice(line, "100", null, "A-1", true));
        register.execute(invoice(line, "100", null, "A-2", false));
        register.execute(invoice(line, "100", null, " ", false));
        assertThat(db.supplierInvoiceRows).hasSize(4);
    }

    @Test
    void facturaDeProveedor_soloSePagaValidada() {
        UUID plan = create.execute(EVENT, PROMOTER, null).getId().value();
        UUID line = add.execute(plan, PROMOTER, fixed("100", null)).id().value();
        UUID invoice = register.execute(invoice(line, "100", null)).getId().value();
        var validate = new ValidateSupplierInvoiceService(db.lookup, db.supplierInvoices);
        var dispute = new DisputeSupplierInvoiceService(db.lookup, db.supplierInvoices);
        var pay = new MarkSupplierInvoicePaidService(db.lookup, db.supplierInvoices);

        assertThatThrownBy(() -> pay.execute(invoice, PROMOTER)).isInstanceOf(InvalidSupplierInvoiceStatusTransitionException.class);
        assertThat(validate.execute(invoice, PROMOTER).getStatus()).isEqualTo(SupplierInvoiceStatus.VALIDATED);
        assertThatThrownBy(() -> validate.execute(invoice, PROMOTER)).isInstanceOf(InvalidSupplierInvoiceStatusTransitionException.class);
        assertThat(pay.execute(invoice, PROMOTER).getStatus()).isEqualTo(SupplierInvoiceStatus.PAID);
        assertThatThrownBy(() -> dispute.execute(invoice, PROMOTER, null)).isInstanceOf(InvalidSupplierInvoiceStatusTransitionException.class);
        assertThatThrownBy(() -> dispute.execute(invoice, STRANGER, null)).isInstanceOf(SupplierInvoiceNotFoundException.class);

        UUID other = register.execute(invoice(line, "1", null)).getId().value();
        assertThat(dispute.execute(other, PROMOTER, "Falta material").getDisputeReason()).isEqualTo("Falta material");
        assertThat(new ListEventSupplierInvoicesService(db.supplierInvoices).execute(EVENT, PROMOTER, PageQuery.of(0, 20)).total()).isEqualTo(2);
    }

    @Test
    void resultado_conElPresupuestoSiNoHayGastosApuntados() {
        assertThatThrownBy(() -> profitAndLoss.execute(EVENT, PROMOTER)).isInstanceOf(EventFinancialPlanNotFoundException.class);
        UUID plan = create.execute(EVENT, PROMOTER, null).getId().value();
        add.execute(plan, PROMOTER, fixed("100", null));
        add.execute(plan, PROMOTER, new CostLineCommand(CostType.VARIABLE, CostSubcategory.SGAE_ROYALTIES, null, null, new BigDecimal("8.5"), null));
        // 210 € cobrados y dos entradas importadas a 20 €: 250 € de taquilla, 227,27 € sin IVA.
        assertThat(profitAndLoss.execute(EVENT, PROMOTER).netProfit()).isEqualTo("107.95");
    }

    @Test
    void resultado_mandanLosGastosDeLaProduccion() {
        create.execute(EVENT, PROMOTER, null);
        when(expenses.findAccounts(EVENT, PROMOTER)).thenReturn(Optional.of(new ProductionAccounts(List.of(
                new ProductionCost(CostSubcategory.PRODUCTION, new BigDecimal("50"), false, true), new ProductionCost(CostSubcategory.OTHER, BigDecimal.TEN, true, false)), null)));
        ProfitAndLoss result = profitAndLoss.execute(EVENT, PROMOTER);
        assertThat(result.fixedCosts()).isEqualTo(euros("50"));
        assertThat(result.variableCosts()).isEqualTo(euros("10"));
        assertThat(result.netProfit()).isEqualTo("167.27");
        assertThatThrownBy(() -> profitAndLoss.execute(EVENT, STRANGER)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void resultado_sumaLoFacturadoAparteDeLasEntradas() {
        create.execute(EVENT, PROMOTER, null);
        when(invoicedIncome.findByEvents(List.of(EVENT), PROMOTER)).thenReturn(List.of(new InvoicedIncome(EVENT, "USD", BigDecimal.ONE),
                new InvoicedIncome(EVENT, "EUR", new BigDecimal("3000"))));
        ProfitAndLoss result = profitAndLoss.execute(EVENT, PROMOTER);
        assertThat(result.invoicedIncome()).isEqualTo(euros("3000"));
        assertThat(result.netProfit()).isEqualTo("3227.27");
    }

    @Test
    void resultado_siEstaCerradaMandaElCierreAunqueNoHayaGastosNiPresupuesto() {
        when(expenses.findAccounts(EVENT, PROMOTER)).thenReturn(Optional.of(new ProductionAccounts(List.of(),
                new ProductionAccounts.Closing(new BigDecimal("2500"), new BigDecimal("900")))));
        ProfitAndLoss result = profitAndLoss.execute(EVENT, PROMOTER);
        assertThat(result.closed()).isTrue();
        assertThat(result.netProfit()).isEqualTo("1600.00");
    }

    @Test
    void resultado_deUnCancelado_soloLoQueYaSeDebe() {
        EventView event = events.get(EVENT);
        when(events.getOwned(EVENT, PROMOTER)).thenReturn(FinanceFixtures.cancelled(event));
        when(tickets.getSales(List.of(EVENT))).thenReturn(Map.of());
        UUID plan = create.execute(EVENT, PROMOTER, null).getId().value();
        add.execute(plan, PROMOTER, fixed("100", null));
        assertThat(profitAndLoss.execute(EVENT, PROMOTER).netProfit()).isEqualTo("0.00");
        when(expenses.findAccounts(EVENT, PROMOTER)).thenReturn(Optional.of(new ProductionAccounts(List.of(
                new ProductionCost(CostSubcategory.PRODUCTION, new BigDecimal("50"), false, true),
                new ProductionCost(CostSubcategory.OTHER, new BigDecimal("700"), false, false)), null)));
        assertThat(profitAndLoss.execute(EVENT, PROMOTER).netProfit()).isEqualTo("-50.00");
    }

    private static CostLineCommand fixed(String amount, String currency) {
        return new CostLineCommand(CostType.FIXED, CostSubcategory.PRODUCTION, "Sonido", new BigDecimal(amount), null, currency);
    }

    private static RegisterSupplierInvoiceCommand invoice(UUID costLine, String amount, String currency) {
        return invoice(costLine, amount, currency, null, false);
    }

    private static RegisterSupplierInvoiceCommand invoice(UUID costLine, String amount, String currency, String number, boolean confirmed) {
        BigDecimal base = new BigDecimal(amount);
        return new RegisterSupplierInvoiceCommand(PROMOTER, EVENT, costLine, new InvoiceParty("Sonido SL", null, null, null, null), number, base,
                base.multiply(new BigDecimal("0.21")), currency, null, null, confirmed);
    }

    private static Money euros(String amount) {
        return Money.of(new BigDecimal(amount), "EUR");
    }
}
