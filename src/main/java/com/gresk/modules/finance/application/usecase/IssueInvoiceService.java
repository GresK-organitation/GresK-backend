package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.finance.application.command.Currencies;
import com.gresk.modules.finance.application.command.IssueInvoiceCommand;
import com.gresk.modules.finance.application.port.in.IssueInvoiceUseCase;
import com.gresk.modules.finance.domain.exception.InvalidInvoiceException;
import com.gresk.modules.finance.domain.model.Invoice;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceNumber;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceParty;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceSeries;
import com.gresk.modules.finance.domain.port.out.InvoiceRepository;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class IssueInvoiceService implements IssueInvoiceUseCase {

    private final InvoiceRepository invoices;
    private final InvoiceIssuing issuing;
    private final EventApi events;

    @Override
    public Invoice execute(IssueInvoiceCommand command) {
        EventView event = events.getOwned(command.eventId(), command.promoterId());
        if (command.issueDate().isAfter(FinanceCalendar.today())) throw new InvalidInvoiceException("La fecha de la factura no puede ser futura.");
        String currency = Currencies.orDefault(command.currency() == null ? event.currency() : command.currency());
        PromoterId promoter = PromoterId.of(command.promoterId());
        InvoiceParty issuer = issuing.issuer(command.promoterId());
        InvoiceNumber number = issuing.nextNumber(promoter, InvoiceSeries.SALES, command.issueDate());
        return invoices.save(Invoice.issue(promoter, new EventId(command.eventId()), number, issuer, command.recipient(), currency,
                command.lines().stream().map(line -> line.toLine(currency)).toList(), command.issueDate(), command.dueDate()));
    }
}
