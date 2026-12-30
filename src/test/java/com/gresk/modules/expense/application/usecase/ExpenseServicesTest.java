package com.gresk.modules.expense.application.usecase;

import com.gresk.modules.contract.api.ContractApi;
import com.gresk.modules.contract.api.PerformanceFeeApi;
import com.gresk.modules.contract.api.PerformanceFeeView;
import com.gresk.modules.email.api.AttachmentScreeningApi;
import com.gresk.modules.email.api.EmailAttachmentApi;
import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.expense.application.command.ExpenseCommand;
import com.gresk.modules.expense.application.command.PayExpensesCommand;
import com.gresk.modules.expense.domain.exception.DuplicateExpenseInvoiceException;
import com.gresk.modules.expense.domain.exception.ExpenseNotFoundException;
import com.gresk.modules.expense.domain.exception.ExpenseRuleException;
import com.gresk.modules.expense.domain.exception.InvalidClosingException;
import com.gresk.modules.expense.domain.exception.InvalidExpenseException;
import com.gresk.modules.expense.domain.model.Expense;
import com.gresk.modules.expense.domain.model.ExpenseId;
import com.gresk.modules.expense.domain.model.ExpenseStatus;
import com.gresk.modules.expense.domain.model.valueobject.ArtistFeeExtras;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseLine;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseRegister;
import com.gresk.modules.expense.domain.port.out.ExpenseRepository;
import com.gresk.modules.finance.api.ArtistPayment;
import com.gresk.modules.finance.api.ArtistPaymentApi;
import com.gresk.modules.finance.api.ContractPaymentsApi;
import com.gresk.modules.finance.api.ContractPaymentsView;
import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.modules.finance.api.InvoicedIncome;
import com.gresk.modules.finance.api.InvoicedIncomeApi;
import com.gresk.modules.finance.api.ProductionAccounts;
import com.gresk.modules.finance.api.ProductionCost;
import com.gresk.modules.finance.api.WithholdingKind;
import com.gresk.modules.show.api.PlannedCostView;
import com.gresk.modules.show.api.ShowApi;
import com.gresk.modules.show.api.ShowFinancesApi;
import com.gresk.modules.show.api.ShowFinancesView;
import com.gresk.modules.show.api.ShowView;
import com.gresk.modules.ticket.api.TicketApi;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.port.out.FileStoragePort;
import com.gresk.shared.domain.valueobject.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ExpenseServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID SHOW = UUID.randomUUID();
    private static final UUID EVENT = UUID.randomUUID();
    private static final UUID CONTRACT = UUID.randomUUID();
    private static final String IBAN = "ES9121000418450200051332";

    private final InMemoryExpenses expenses = new InMemoryExpenses();
    private final ShowFinancesApi finances = mock();
    private final ShowApi shows = mock();
    private final EventApi events = mock();
    private final TicketApi tickets = mock();
    private final PerformanceFeeApi fees = mock();
    private final ContractPaymentsApi payments = mock();
    private final InvoicedIncomeApi invoices = mock();
    private final ArtistPaymentApi artistPayments = mock();
    private final ContractApi contracts = mock();
    private final EmailAttachmentApi emailAttachments = mock();
    private final AttachmentScreeningApi screening = mock();
    private final FileStoragePort storage = mock();

    private final ExpenseRegisters registers = new ExpenseRegisters(expenses, finances, events, tickets, fees, payments, invoices);
    private final OwnedExpenses owned = new OwnedExpenses(expenses);
    private final EmailInvoices emailInvoices = new EmailInvoices(emailAttachments);
    private final ExpenseDocuments documents = new ExpenseDocuments(registers, owned, expenses, storage);
    private final DuplicateInvoices duplicates = new DuplicateInvoices(expenses);
    private final CreateExpenseService create = new CreateExpenseService(registers, expenses, emailInvoices, duplicates);
    private final UpdateExpenseService update = new UpdateExpenseService(registers, owned, expenses, emailInvoices, duplicates);
    private final ApproveExpenseService approve = new ApproveExpenseService(registers, owned, expenses);
    private final ReopenExpenseService reopen = new ReopenExpenseService(registers, owned, expenses);
    private final DeleteExpenseService delete = new DeleteExpenseService(documents);
    private final PayExpensesService pay = new PayExpensesService(registers, owned, expenses, artistPayments);
    private final AttachExpenseDocumentService attach = new AttachExpenseDocumentService(registers, documents, screening, storage);
    private final GetExpenseDocumentUrlService documentUrl = new GetExpenseDocumentUrlService(registers, owned, contracts, emailAttachments, storage);
    private final CloseProductionService close = new CloseProductionService(registers, shows);

    @BeforeEach
    void produccionTerminadaSinContratos() {
        show("FINALIZADO", null);
        contracts(List.of());
        when(screening.findProblem(anyString(), any())).thenReturn(Optional.empty());
    }

    @Test
    void crear_conUnFicheroDeUnCorreoDeLaProduccion() {
        UUID attachment = UUID.randomUUID();
        when(emailAttachments.findNameInShow(attachment, SHOW, PROMOTER)).thenReturn(Optional.of("factura.pdf"));
        UUID id = create.execute(SHOW, PROMOTER, command("100", null, attachment)).value();

        assertThat(line(id).documentName()).isEqualTo("factura.pdf");
        when(emailAttachments.downloadUrl(attachment, PROMOTER)).thenReturn("https://correo");
        assertThat(documentUrl.execute(SHOW, id, PROMOTER)).isEqualTo("https://correo");

        assertThatThrownBy(() -> create.execute(SHOW, PROMOTER, command("100", null, UUID.randomUUID()))).isInstanceOf(InvalidExpenseException.class);
        assertThat(expenses.all).hasSize(1);
    }

    @Test
    void facturaRepetida_avisaSalvoQueSeConfirme() {
        create.execute(SHOW, PROMOTER, numbered("Sala", "A-1", false));
        assertThatThrownBy(() -> create.execute(SHOW, PROMOTER, numbered("SALA", " a-1 ", false))).isInstanceOf(DuplicateExpenseInvoiceException.class)
                .hasMessageContaining("a-1");
        create.execute(SHOW, PROMOTER, numbered("Otra sala", "A-1", false));
        create.execute(SHOW, PROMOTER, numbered("Sala", null, false));
        UUID confirmed = create.execute(SHOW, PROMOTER, numbered("Sala", "A-1", true)).value();
        assertThat(expenses.all).hasSize(4);

        // La que ya se confirmó no vuelve a avisar mientras no cambie de número.
        update.execute(SHOW, confirmed, PROMOTER, numbered("Sala", "A-1", false));
        update.execute(SHOW, confirmed, PROMOTER, numbered("Sala", "A-2", false));
        assertThatThrownBy(() -> update.execute(SHOW, confirmed, PROMOTER, numbered("Sala", "A-1", false)))
                .isInstanceOf(DuplicateExpenseInvoiceException.class);
        assertThat(line(confirmed).invoiceNumber()).isEqualTo("A-2");
    }

    @Test
    void produccionAjena_noExiste() {
        UUID other = UUID.randomUUID();
        assertThatThrownBy(() -> registers.get(SHOW, other)).isInstanceOf(ExpenseNotFoundException.class);
        assertThatThrownBy(() -> create.execute(SHOW, other, command("1", null, null))).isInstanceOf(ExpenseNotFoundException.class);
        assertThatThrownBy(() -> approve.execute(SHOW, UUID.randomUUID(), PROMOTER)).isInstanceOf(ExpenseNotFoundException.class);
    }

    @Test
    void produccionCerrada_soloDejaPagar() {
        UUID approved = expense("10", null);
        approve.execute(SHOW, approved, PROMOTER);
        show("LIQUIDADO", new ShowFinancesView.Closing(1, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ZERO, Instant.EPOCH));

        assertThatThrownBy(() -> create.execute(SHOW, PROMOTER, command("1", null, null))).isInstanceOf(ExpenseRuleException.class);
        assertThatThrownBy(() -> reopen.execute(SHOW, approved, PROMOTER)).isInstanceOf(ExpenseRuleException.class);
        assertThatThrownBy(() -> delete.execute(SHOW, approved, PROMOTER)).isInstanceOf(ExpenseRuleException.class);
        assertThat(line(approved).status()).isEqualTo(ExpenseStatus.APPROVED);
        pay.execute(SHOW, PROMOTER, new PayExpensesCommand(List.of(approved), null, "Efectivo"));
        assertThat(line(approved).status()).isEqualTo(ExpenseStatus.PAID);
        reopen.execute(SHOW, approved, PROMOTER);
        assertThat(line(approved).status()).isEqualTo(ExpenseStatus.APPROVED);
    }

    @Test
    void pagar_compruebaFechaEIban() {
        UUID id = expense("10", null);
        approve.execute(SHOW, id, PROMOTER);
        assertThatThrownBy(() -> pay.execute(SHOW, PROMOTER, new PayExpensesCommand(List.of(), null, null))).isInstanceOf(InvalidExpenseException.class);
        assertThatThrownBy(() -> pay.execute(SHOW, PROMOTER, new PayExpensesCommand(List.of(id), LocalDate.now().plusDays(3), null)))
                .isInstanceOf(InvalidExpenseException.class);
        assertThatThrownBy(() -> pay.execute(SHOW, PROMOTER, new PayExpensesCommand(List.of(id), null, null)))
                .isInstanceOf(ExpenseRuleException.class).hasMessageContaining("IBAN");

        expense("20", IBAN); // el IBAN del mismo proveedor se recuerda
        pay.execute(SHOW, PROMOTER, new PayExpensesCommand(List.of(id, id), LocalDate.of(2026, 1, 1), " "));
        assertThat(line(id).paymentMethod()).isEqualTo("Transferencia");
        assertThatThrownBy(() -> pay.execute(SHOW, PROMOTER, new PayExpensesCommand(List.of(id), null, "Efectivo")))
                .isInstanceOf(ExpenseRuleException.class).hasMessageContaining("ya está pagado");
    }

    @Test
    void cacheDeArtista_seGestionaEnSuContrato() {
        contracts(List.of(fee()));
        assertThatThrownBy(() -> approve.execute(SHOW, CONTRACT, PROMOTER)).isInstanceOf(ExpenseRuleException.class);
        assertThatThrownBy(() -> reopen.execute(SHOW, CONTRACT, PROMOTER)).isInstanceOf(ExpenseRuleException.class);
        assertThatThrownBy(() -> delete.execute(SHOW, CONTRACT, PROMOTER)).isInstanceOf(ExpenseRuleException.class);
        assertThatThrownBy(() -> attach.execute(SHOW, CONTRACT, PROMOTER, file())).isInstanceOf(ExpenseRuleException.class);
        when(contracts.getSignedPdfUrl(CONTRACT, PROMOTER)).thenReturn("https://contrato");
        assertThat(documentUrl.execute(SHOW, CONTRACT, PROMOTER)).isEqualTo("https://contrato");
    }

    @Test
    void pagarAUnArtista_sinPlazos_anotaElRestoDelCacheConSuRetencion() {
        contracts(List.of(fee()));
        update.execute(SHOW, CONTRACT, PROMOTER, taxes("10", "15", IBAN));
        assertThat(line(CONTRACT).pending()).isEqualByComparingTo("950");

        pay.execute(SHOW, PROMOTER, new PayExpensesCommand(List.of(CONTRACT), LocalDate.of(2026, 1, 1), null));
        verify(artistPayments).payRemainingFee(CONTRACT, null, PROMOTER, Money.of(new BigDecimal("1000"), "EUR"),
                new ArtistPayment(LocalDate.of(2026, 1, 1), "Transferencia", WithholdingKind.IRPF_DOMESTIC, new BigDecimal("15")));
    }

    @Test
    void pagarAUnArtista_conPlazos_pagaElSiguiente_yYaPagadoNoCambiaImpuestos() {
        contracts(List.of(fee()));
        UUID installment = UUID.randomUUID();
        installments(new ContractPaymentsView.Installment(installment, "DEPOSIT", null, new BigDecimal("400"), LocalDate.EPOCH, "PENDING", null, null));
        pay.execute(SHOW, PROMOTER, new PayExpensesCommand(List.of(CONTRACT), LocalDate.of(2026, 1, 1), "Efectivo"));
        verify(artistPayments).payInstallment(installment, PROMOTER,
                new ArtistPayment(LocalDate.of(2026, 1, 1), "Efectivo", WithholdingKind.NONE, null));

        installments(new ContractPaymentsView.Installment(installment, "DEPOSIT", null, new BigDecimal("1000"), LocalDate.EPOCH, "PAID", LocalDate.EPOCH, null));
        assertThatThrownBy(() -> update.execute(SHOW, CONTRACT, PROMOTER, taxes("10", null, null))).isInstanceOf(ExpenseRuleException.class);
        update.execute(SHOW, CONTRACT, PROMOTER, taxes(null, null, IBAN));
        assertThat(line(CONTRACT).iban()).isEqualTo(IBAN);
    }

    @Test
    void contratoSoloVinculadoAlEvento_esDeLaProduccionQueLoVende() {
        PerformanceFeeView byEvent = new PerformanceFeeView(CONTRACT, null, EVENT, "C-1", "SIGNED", true, null, new BigDecimal("1000"), null, null, false);
        PerformanceFeeView unlinked = new PerformanceFeeView(UUID.randomUUID(), null, null, "C-2", "SIGNED", true, null, BigDecimal.ONE, null, null, false);
        when(finances.findAll(PROMOTER)).thenReturn(List.of(finance("FINALIZADO", null)));
        when(fees.findAll(PROMOTER)).thenReturn(List.of(byEvent, unlinked));
        assertThat(registers.findAll(PROMOTER)).singleElement().extracting(ExpenseRegister::lines).asList().hasSize(1);
    }

    @Test
    void importar_unaSolaVez_ySinRepetirElCache() {
        ImportPlannedCostsService importCosts = new ImportPlannedCostsService(registers, expenses, finances);
        contracts(List.of(fee()));
        when(finances.findPlannedCosts(SHOW, PROMOTER)).thenReturn(List.of(new PlannedCostView("VENUE_RENTAL", "Sala", BigDecimal.TEN),
                new PlannedCostView("ARTIST_FEES", "Caché", BigDecimal.TEN), new PlannedCostView("TICKETING_FEES", "Venta", BigDecimal.ONE),
                new PlannedCostView("PRODUCTION_TECHNICAL", "Sonido", BigDecimal.ONE), new PlannedCostView("INSURANCE", "Seguro", BigDecimal.ONE),
                new PlannedCostView("STAFF", "Personal", BigDecimal.ONE), new PlannedCostView("OTHER", "Nada", BigDecimal.ZERO)));
        importCosts.execute(SHOW, PROMOTER);
        assertThat(expenses.all.values()).extracting(expense -> expense.getDetails().category()).containsExactly(CostSubcategory.VENUE_RENTAL,
                CostSubcategory.TICKETING_COMMISSION, CostSubcategory.PRODUCTION, CostSubcategory.INSURANCE, CostSubcategory.OTHER);
        assertThatThrownBy(() -> importCosts.execute(SHOW, PROMOTER)).isInstanceOf(ExpenseRuleException.class);
    }

    @Test
    void factura_seSube_seSustituyeYSeBorraConElGasto() {
        UUID id = expense("10", null);
        assertThatThrownBy(() -> documentUrl.execute(SHOW, id, PROMOTER)).isInstanceOf(ExpenseNotFoundException.class);

        attach.execute(SHOW, id, PROMOTER, file());
        String first = expenses.all.get(new ExpenseId(id)).getUploadedKey();
        assertThat(first).startsWith("expenses/" + PROMOTER + "/" + id + "/");
        assertThat(line(id).documentName()).isEqualTo("factura.pdf");
        when(storage.signedDownloadUrl(eq(first), eq("factura.pdf"), any())).thenReturn(new FileStoragePort.SignedUrl("https://s3", Instant.EPOCH));
        assertThat(documentUrl.execute(SHOW, id, PROMOTER)).isEqualTo("https://s3");

        doThrow(new IllegalStateException("El almacén no contesta")).when(storage).delete(first);
        attach.execute(SHOW, id, PROMOTER, new FileUpload(null, null, new byte[]{1}));
        String second = expenses.all.get(new ExpenseId(id)).getUploadedKey();
        verify(storage).delete(first);
        assertThat(line(id).documentName()).isEqualTo("factura");

        delete.execute(SHOW, id, PROMOTER);
        verify(storage).delete(second);
        assertThat(expenses.all).isEmpty();
    }

    @Test
    void factura_conProblemas_noSeSube_ySiFallaElGuardadoNoQuedaSuelta() {
        UUID id = expense("10", null);
        when(screening.findProblem(eq("virus.exe"), any())).thenReturn(Optional.of("No se admite"));
        assertThatThrownBy(() -> attach.execute(SHOW, id, PROMOTER, new FileUpload("virus.exe", null, new byte[]{1})))
                .isInstanceOf(InvalidExpenseException.class).hasMessage("No se admite");
        verifyNoInteractions(storage);

        expenses.broken = true;
        assertThatThrownBy(() -> attach.execute(SHOW, id, PROMOTER, file())).isInstanceOf(IllegalStateException.class);
        verify(storage).delete(startsWith("expenses/"));
    }

    @Test
    void cerrar_pasaLosCostesDelRegistro() {
        assertThatThrownBy(() -> close.execute(SHOW, PROMOTER, -1, BigDecimal.ONE)).isInstanceOf(InvalidClosingException.class);
        assertThatThrownBy(() -> close.execute(SHOW, PROMOTER, 1, null)).isInstanceOf(InvalidClosingException.class);
        UUID id = expense("10", null);
        assertThatThrownBy(() -> close.execute(SHOW, PROMOTER, 1, BigDecimal.ONE)).isInstanceOf(ExpenseRuleException.class);
        verify(shows, never()).settle(any(), any(), eq(1), any(), any());
        approve.execute(SHOW, id, PROMOTER);
        close.execute(SHOW, PROMOTER, 1, BigDecimal.ONE);
        verify(shows).settle(SHOW, PROMOTER, 1, BigDecimal.ONE, new BigDecimal("10.00"));
    }

    @Test
    void costesParaFinanzas_siNoHayGastosNoDicenNada() {
        ProductionCostService costs = new ProductionCostService(shows, registers);
        when(shows.findByEvent(EVENT, PROMOTER)).thenReturn(Optional.of(new ShowView(SHOW, "Bolo", EVENT)));
        assertThat(costs.findAccounts(EVENT, PROMOTER)).isEmpty();
        expense("10", null);
        assertThat(costs.findAccounts(EVENT, PROMOTER)).hasValue(
                new ProductionAccounts(List.of(new ProductionCost(CostSubcategory.OTHER, new BigDecimal("10.00"), false, true)), null));
        assertThat(costs.findAccounts(UUID.randomUUID(), PROMOTER)).isEmpty();
    }

    @Test
    void costesParaFinanzas_siEstaCerradaMandaElCierre() {
        when(shows.findByEvent(EVENT, PROMOTER)).thenReturn(Optional.of(new ShowView(SHOW, "Bolo", EVENT)));
        show("LIQUIDADO", new ShowFinancesView.Closing(80, new BigDecimal("2500"), new BigDecimal("900"), new BigDecimal("1600"), Instant.EPOCH));
        assertThat(new ProductionCostService(shows, registers).findAccounts(EVENT, PROMOTER))
                .hasValue(new ProductionAccounts(List.of(), new ProductionAccounts.Closing(new BigDecimal("2500"), new BigDecimal("900"))));
    }

    @Test
    void loFacturadoAparte_soloEnLaMonedaDelConcierto() {
        when(invoices.findByEvents(Set.of(EVENT), PROMOTER)).thenReturn(List.of(new InvoicedIncome(EVENT, "USD", BigDecimal.ONE),
                new InvoicedIncome(EVENT, "EUR", new BigDecimal("3000"))));
        assertThat(registers.get(SHOW, PROMOTER).production().invoicedIncome()).isEqualByComparingTo("3000");
    }

    private void show(String status, ShowFinancesView.Closing closing) {
        when(finances.find(SHOW, PROMOTER)).thenReturn(Optional.of(finance(status, closing)));
    }

    private static ShowFinancesView finance(String status, ShowFinancesView.Closing closing) {
        return new ShowFinancesView(SHOW, "Bolo", status, null, EVENT, closing);
    }

    private void contracts(List<PerformanceFeeView> views) {
        when(fees.findByShow(SHOW, EVENT, PROMOTER)).thenReturn(views);
    }

    private static PerformanceFeeView fee() {
        return new PerformanceFeeView(CONTRACT, SHOW, EVENT, "C-1", "SIGNED", true, "Banda", new BigDecimal("1000"), null, null, true);
    }

    private void installments(ContractPaymentsView.Installment installment) {
        when(payments.findByContracts(List.of(CONTRACT), PROMOTER)).thenReturn(Map.of(CONTRACT, new ContractPaymentsView(null, List.of(installment))));
    }

    private UUID expense(String actual, String iban) {
        return create.execute(SHOW, PROMOTER, command(actual, iban, null)).value();
    }

    private ExpenseLine line(UUID id) {
        return registers.get(SHOW, PROMOTER).line(id);
    }

    private static ExpenseCommand command(String actual, String iban, UUID attachment) {
        return new ExpenseCommand(CostSubcategory.OTHER, "Sala", null, null, null, new BigDecimal(actual), null, null, null, null, null, iban, attachment, false);
    }

    private static ExpenseCommand numbered(String beneficiary, String number, boolean confirmed) {
        return new ExpenseCommand(CostSubcategory.OTHER, beneficiary, null, null, null, BigDecimal.TEN, null, null, null, null, number, null, null, confirmed);
    }

    private static ExpenseCommand taxes(String vat, String withholding, String iban) {
        return new ExpenseCommand(null, null, null, null, null, null, vat == null ? null : new BigDecimal(vat),
                withholding == null ? null : new BigDecimal(withholding), null, null, null, iban, null, false);
    }

    private static FileUpload file() {
        return new FileUpload("C:\\facturas\\factura.pdf", "application/pdf", new byte[]{1});
    }

    private static final class InMemoryExpenses implements ExpenseRepository {

        final Map<ExpenseId, Expense> all = new LinkedHashMap<>();
        final Map<UUID, ArtistFeeExtras> extras = new HashMap<>();
        boolean broken;

        @Override
        public Expense save(Expense expense) {
            if (broken) throw new IllegalStateException("La base de datos no contesta");
            all.put(expense.getId(), expense);
            return expense;
        }

        /** Una copia: lo que se cambia y no se guarda, no cuenta. */
        @Override
        public Optional<Expense> findByIdAndPromoterId(ExpenseId id, PromoterId promoterId) {
            return Optional.ofNullable(all.get(id)).filter(expense -> expense.getPromoterId().equals(promoterId))
                    .map(expense -> Expense.reconstitute(expense.getId(), expense.getPromoterId(), expense.getShowId(), expense.getCreatedAt(),
                            expense.getDetails(), expense.getStatus(), expense.getDocument(), expense.getPaidDate(), expense.getPaymentMethod()));
        }

        @Override
        public List<Expense> findByShow(UUID showId, PromoterId promoterId) {
            return findByPromoter(promoterId).stream().filter(expense -> expense.getShowId().equals(showId)).toList();
        }

        @Override
        public List<Expense> findByPromoter(PromoterId promoterId) {
            return all.values().stream().filter(expense -> expense.getPromoterId().equals(promoterId)).toList();
        }

        @Override
        public boolean existsOtherWithInvoice(ExpenseId id, PromoterId promoterId, String beneficiary, String invoiceNumber) {
            return findByPromoter(promoterId).stream().filter(expense -> !expense.getId().equals(id)).map(Expense::getDetails)
                    .anyMatch(details -> beneficiary.equalsIgnoreCase(details.beneficiary()) && invoiceNumber.equalsIgnoreCase(details.invoiceNumber()));
        }

        @Override
        public void delete(Expense expense) {
            all.remove(expense.getId());
        }

        @Override
        public ArtistFeeExtras save(ArtistFeeExtras changed) {
            extras.put(changed.contractId(), changed);
            return changed;
        }

        @Override
        public Map<UUID, ArtistFeeExtras> findExtras(PromoterId promoterId) {
            return extras;
        }

        @Override
        public Map<String, String> findLatestIbans(PromoterId promoterId) {
            Map<String, String> ibans = new HashMap<>();
            findByPromoter(promoterId).stream().map(Expense::getDetails).filter(details -> details.iban() != null)
                    .forEach(details -> ibans.put(details.beneficiary().toLowerCase(Locale.ROOT), details.iban()));
            return ibans;
        }
    }
}
