package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.contract.api.CompanyProfileApi;
import com.gresk.modules.contract.api.CompanyProfileView;
import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.finance.application.command.IssueInvoiceCommand;
import com.gresk.modules.finance.application.dto.InvoicePdf;
import com.gresk.modules.finance.domain.exception.InvalidInvoiceException;
import com.gresk.modules.finance.domain.exception.InvoiceAlreadyRectifiedException;
import com.gresk.modules.finance.domain.exception.InvoiceDateOutOfOrderException;
import com.gresk.modules.finance.domain.exception.InvoiceIssuerIncompleteException;
import com.gresk.modules.finance.domain.exception.InvoiceNotFoundException;
import com.gresk.modules.finance.domain.model.Invoice;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceParty;
import com.gresk.shared.domain.PageQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class InvoiceServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID EVENT = UUID.randomUUID();
    private static final LocalDate TODAY = FinanceCalendar.today();

    private final InMemoryFinance db = new InMemoryFinance();
    private final EventApi events = mock(EventApi.class);
    private final CompanyProfileApi companies = mock(CompanyProfileApi.class);
    private final InvoiceIssuing issuing = new InvoiceIssuing(db.counters, companies);
    private final IssueInvoiceService issue = new IssueInvoiceService(db.invoices, issuing, events);
    private final RectifyInvoiceService rectify = new RectifyInvoiceService(db.lookup, db.invoices, issuing);
    private final MarkInvoicePaidService markPaid = new MarkInvoicePaidService(db.lookup, db.invoices);

    @BeforeEach
    void promotora() {
        when(events.getOwned(EVENT, PROMOTER)).thenReturn(FinanceFixtures.event(EVENT, PROMOTER, "20", "EUR"));
        company("Promotora SL");
    }

    @Test
    void cadaSerieYAno_llevaSuNumeracion() {
        LocalDate lastYear = TODAY.minusYears(1);
        assertThat(issue.execute(command(lastYear)).getNumber()).isEqualTo("INV-" + lastYear.getYear() + "-001");
        Invoice first = issue.execute(command(TODAY));
        assertThat(first.getNumber()).isEqualTo("INV-" + TODAY.getYear() + "-001");
        assertThat(rectify.execute(first.getId().value(), PROMOTER, "Error").getNumber()).isEqualTo("RECT-" + TODAY.getYear() + "-001");
        assertThat(issue.execute(command(TODAY)).getNumber()).isEqualTo("INV-" + TODAY.getYear() + "-002");
    }

    @Test
    void lasFechas_niFuturasNiAnterioresALaUltima() {
        assertThatThrownBy(() -> issue.execute(command(TODAY.plusDays(1)))).isInstanceOf(InvalidInvoiceException.class);
        LocalDate lastYear = LocalDate.of(TODAY.getYear() - 1, 6, 1);
        issue.execute(command(lastYear));
        assertThatThrownBy(() -> issue.execute(command(lastYear.minusDays(1)))).isInstanceOf(InvoiceDateOutOfOrderException.class);
    }

    @Test
    void laFactura_guardaLosDatosDeLaPromotoraDeEseDia() {
        Invoice invoice = issue.execute(command(TODAY));
        company("Otro nombre SL");
        assertThat(db.invoices.findByIdAndPromoterId(invoice.getId(), invoice.getPromoterId()).orElseThrow().getIssuer().name()).isEqualTo("Promotora SL");
        assertThat(rectify.execute(invoice.getId().value(), PROMOTER, "Error").getIssuer().name()).isEqualTo("Otro nombre SL");
    }

    @Test
    void sinDatosFiscales_noSeGastaNingunNumero() {
        when(companies.find(PROMOTER)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> issue.execute(command(TODAY))).isInstanceOf(InvoiceIssuerIncompleteException.class);
        when(companies.find(PROMOTER)).thenReturn(Optional.of(new CompanyProfileView("Promotora SL", null, "Calle", "ES", null)));
        assertThatThrownBy(() -> issue.execute(command(TODAY))).isInstanceOf(InvoiceIssuerIncompleteException.class);
        assertThat(db.counterRows).isEmpty();
    }

    @Test
    void unaCobrada_soloSeRectificaUnaVez() {
        UUID invoice = issue.execute(command(TODAY)).getId().value();
        markPaid.execute(invoice, PROMOTER);
        rectify.execute(invoice, PROMOTER, "Devolución");
        assertThatThrownBy(() -> rectify.execute(invoice, PROMOTER, "Devolución")).isInstanceOf(InvoiceAlreadyRectifiedException.class);
        assertThatThrownBy(() -> rectify.execute(invoice, UUID.randomUUID(), "Devolución")).isInstanceOf(InvoiceNotFoundException.class);
        assertThat(new ListEventInvoicesService(db.invoices).execute(EVENT, PROMOTER, PageQuery.of(0, 20)).total()).isEqualTo(2);
    }

    @Test
    void pdf_deUnaFacturaPropia() {
        Invoice invoice = issue.execute(command(TODAY));
        InvoicePdf pdf = new GenerateInvoicePdfService(db.lookup, any -> new byte[]{1}).execute(invoice.getId().value(), PROMOTER);
        assertThat(pdf.invoiceNumber()).isEqualTo(invoice.getNumber());
        assertThat(pdf.content()).containsExactly(1);
    }

    private void company(String name) {
        when(companies.find(PROMOTER)).thenReturn(Optional.of(new CompanyProfileView(name, "B00000000", "Calle 2, Girona", "ES", null)));
    }

    private static IssueInvoiceCommand command(LocalDate date) {
        return new IssueInvoiceCommand(PROMOTER, EVENT, new InvoiceParty("Marca SA", "A00000000", "Calle 1", "ES", null), null,
                List.of(new IssueInvoiceCommand.Line("Patrocinio", 1, new BigDecimal("100"), new BigDecimal("21"))), date, date.plusDays(30));
    }
}
