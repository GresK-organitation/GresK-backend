package com.gresk.modules.finance.domain.model;

import com.gresk.modules.finance.domain.exception.InvalidInvoiceException;
import com.gresk.modules.finance.domain.exception.InvalidInvoiceStatusTransitionException;
import com.gresk.modules.finance.domain.exception.InvoiceAlreadyRectifiedException;
import com.gresk.modules.finance.domain.exception.InvoiceIssuerIncompleteException;
import com.gresk.modules.finance.domain.exception.InvoiceNotRectifiableException;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceLine;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceNumber;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceParty;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceTax;
import com.gresk.modules.finance.domain.model.valueobject.Rectification;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

/**
 * Una factura emitida por la promotora. Nace emitida y no se modifica nunca: si está mal, se rectifica con otra factura que la deja a
 * cero. Solo cambia si está cobrada.
 */
@Getter
public final class Invoice {

    private static final BigDecimal MAX_TOTAL = new BigDecimal("9999999999.99");

    private final InvoiceId id;
    private final PromoterId promoterId;
    private final EventId eventId;
    private final String number;
    /** Sin NIF ni domicilio en las facturas emitidas antes del 2026-12-24, que no los guardaban. */
    private final InvoiceParty issuer;
    private final InvoiceParty recipient;
    private final String currency;
    private final List<InvoiceLine> lines;
    private final BigDecimal subtotal;
    private final BigDecimal taxAmount;
    private final BigDecimal total;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    /** {@code null} si no es una rectificativa. */
    private final Rectification rectification;
    private InvoiceStatus status;

    private Invoice(InvoiceId id, PromoterId promoterId, EventId eventId, String number, InvoiceParty issuer, InvoiceParty recipient, String currency,
                    List<InvoiceLine> lines, BigDecimal subtotal, BigDecimal taxAmount, BigDecimal total, LocalDate issueDate, LocalDate dueDate,
                    Rectification rectification, InvoiceStatus status) {
        this.id = id;
        this.promoterId = promoterId;
        this.eventId = eventId;
        this.number = number;
        this.issuer = issuer;
        this.recipient = recipient;
        this.currency = currency;
        this.lines = List.copyOf(lines);
        this.subtotal = subtotal;
        this.taxAmount = taxAmount;
        this.total = total;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.rectification = rectification;
        this.status = status;
    }

    /** @param number recién sacado de su serie; si algo falla después, la transacción tiene que deshacerse para no dejar un hueco */
    public static Invoice issue(PromoterId promoterId, EventId eventId, InvoiceNumber number, InvoiceParty issuer, InvoiceParty recipient,
                                String currency, List<InvoiceLine> lines, LocalDate issueDate, LocalDate dueDate) {
        if (!recipient.isIdentified()) throw new InvalidInvoiceException("El cliente necesita nombre, NIF y dirección.");
        if (lines.isEmpty()) throw new InvalidInvoiceException("La factura necesita al menos una línea.");
        if (lines.stream().anyMatch(line -> line.quantity() < 0)) throw new InvalidInvoiceException("La cantidad tiene que ser mayor que cero.");
        if (dueDate.isBefore(issueDate)) throw new InvalidInvoiceException("El vencimiento no puede ser anterior a la fecha de la factura.");
        return create(promoterId, eventId, number, issuer, recipient, currency, lines, issueDate, dueDate, null, InvoiceStatus.ISSUED);
    }

    public static Invoice reconstitute(InvoiceId id, PromoterId promoterId, EventId eventId, String number, InvoiceParty issuer, InvoiceParty recipient,
                                       String currency, List<InvoiceLine> lines, BigDecimal subtotal, BigDecimal taxAmount, BigDecimal total,
                                       LocalDate issueDate, LocalDate dueDate, Rectification rectification, InvoiceStatus status) {
        return new Invoice(id, promoterId, eventId, number, issuer, recipient, currency, lines, subtotal, taxAmount, total, issueDate, dueDate,
                rectification, status);
    }

    private static Invoice create(PromoterId promoterId, EventId eventId, InvoiceNumber number, InvoiceParty issuer, InvoiceParty recipient,
                                  String currency, List<InvoiceLine> lines, LocalDate issueDate, LocalDate dueDate, Rectification rectification,
                                  InvoiceStatus status) {
        if (!issuer.isIdentified()) throw new InvoiceIssuerIncompleteException();
        BigDecimal subtotal = sum(lines, InvoiceLine::subtotal);
        BigDecimal tax = sum(lines, InvoiceLine::tax);
        BigDecimal total = subtotal.add(tax);
        if (total.abs().compareTo(MAX_TOTAL) > 0) throw new InvalidInvoiceException("El total de la factura es demasiado alto.");
        return new Invoice(InvoiceId.generate(), promoterId, eventId, number.toString(), issuer, recipient, currency, lines, subtotal, tax, total,
                issueDate, dueDate, rectification, status);
    }

    /** @throws InvoiceNotRectifiableException si ella misma es una rectificativa */
    public void requireRectifiable() {
        if (rectification != null) throw new InvoiceNotRectifiableException();
        if (status == InvoiceStatus.CANCELLED) throw new InvoiceAlreadyRectifiedException(number);
    }

    /**
     * Emite la factura que deja esta a cero. Si aún no se había cobrado, ya no hay nada pendiente en ninguna de las dos; si se había
     * cobrado, la rectificativa queda pendiente hasta que se devuelva el dinero.
     *
     * @param currentIssuer los datos de la promotora hoy
     */
    public Invoice rectify(InvoiceNumber rectifyingNumber, InvoiceParty currentIssuer, LocalDate date, String reason) {
        requireRectifiable();
        InvoiceStatus rectifyingStatus = status == InvoiceStatus.PAID ? InvoiceStatus.ISSUED : InvoiceStatus.CANCELLED;
        Invoice rectifying = create(promoterId, eventId, rectifyingNumber, currentIssuer, recipient, currency, InvoiceLine.reversed(lines), date, date,
                new Rectification(id, number, issueDate, reason), rectifyingStatus);
        if (status == InvoiceStatus.ISSUED) status = InvoiceStatus.CANCELLED;
        return rectifying;
    }

    public void markPaid() {
        if (status != InvoiceStatus.ISSUED) {
            throw new InvalidInvoiceStatusTransitionException(status == InvoiceStatus.PAID
                    ? "Esta factura ya está cobrada." : "Esta factura está anulada: no hay nada que cobrar.");
        }
        status = InvoiceStatus.PAID;
    }

    /** El desglose del IVA, del tipo más alto al más bajo. */
    public List<InvoiceTax> taxes() {
        Map<BigDecimal, List<InvoiceLine>> byRate = new TreeMap<>(Comparator.reverseOrder());
        for (InvoiceLine line : lines) byRate.computeIfAbsent(line.taxRatePercentage(), rate -> new ArrayList<>()).add(line);
        return byRate.entrySet().stream()
                .map(rate -> new InvoiceTax(rate.getKey(), sum(rate.getValue(), InvoiceLine::subtotal), sum(rate.getValue(), InvoiceLine::tax))).toList();
    }

    private static BigDecimal sum(List<InvoiceLine> lines, Function<InvoiceLine, BigDecimal> amount) {
        return lines.stream().map(amount).reduce(Money.round(BigDecimal.ZERO), BigDecimal::add);
    }
}
