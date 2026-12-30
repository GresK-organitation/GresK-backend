package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.contract.api.CompanyProfileApi;
import com.gresk.modules.finance.domain.exception.InvoiceIssuerIncompleteException;
import com.gresk.modules.finance.domain.model.InvoiceCounter;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceNumber;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceParty;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceSeries;
import com.gresk.modules.finance.domain.port.out.InvoiceCounterRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

/** Lo que hace falta para emitir cualquier factura: quién la emite y qué número lleva. */
@Component
@RequiredArgsConstructor
class InvoiceIssuing {

    private final InvoiceCounterRepository counters;
    private final CompanyProfileApi companies;

    /** @throws InvoiceIssuerIncompleteException si la promotora no ha rellenado sus datos fiscales */
    InvoiceParty issuer(UUID promoterId) {
        InvoiceParty issuer = companies.find(promoterId)
                .map(company -> new InvoiceParty(company.name(), company.taxId(), company.address(), company.country(), company.email()))
                .orElseThrow(InvoiceIssuerIncompleteException::new);
        if (!issuer.isIdentified()) throw new InvoiceIssuerIncompleteException();
        return issuer;
    }

    /** Reserva el siguiente número de la serie. Si la transacción se deshace, el número vuelve a quedar libre. */
    @Transactional(propagation = Propagation.MANDATORY)
    InvoiceNumber nextNumber(PromoterId promoterId, InvoiceSeries series, LocalDate issueDate) {
        InvoiceCounter counter = counters.lock(promoterId, series, issueDate.getYear());
        InvoiceNumber number = counter.next(issueDate);
        counters.save(counter);
        return number;
    }
}
