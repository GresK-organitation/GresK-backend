package com.gresk.modules.ticket.domain.model;

import com.gresk.shared.domain.id.TicketId;
import com.gresk.shared.domain.id.EventId;
import com.gresk.modules.ticket.domain.exception.InvalidTicketStateException;
import com.gresk.modules.ticket.domain.exception.TicketAlreadyUsedException;
import com.gresk.shared.domain.id.UserId;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

public final class Ticket {

    private final TicketId id;
    private final UserId userId;
    private final EventId eventId;
    private QrCode qrCode;                // null hasta que se confirma el pago
    private TicketStatus status;
    private ZonedDateTime purchasedAt;    // en PENDING_PAYMENT, cuándo se reservó la plaza
    private ZonedDateTime usedAt;
    private final BigDecimal pricePaid;   // null solo en entradas importadas sin precio

    private Ticket(TicketId id, UserId userId, EventId eventId,
                   QrCode qrCode, TicketStatus status, ZonedDateTime purchasedAt, ZonedDateTime usedAt,
                   BigDecimal pricePaid) {
        this.id = id;
        this.userId = userId;
        this.eventId = eventId;
        this.qrCode = qrCode;
        this.status = status;
        this.purchasedAt = purchasedAt;
        this.usedAt = usedAt;
        this.pricePaid = pricePaid;
    }

    /** Reserva una plaza a la espera del cobro. */
    public static Ticket reserve(UUID userId, UUID eventId, BigDecimal price) {
        return new Ticket(TicketId.generate(), UserId.of(userId), new EventId(eventId), null,
                TicketStatus.PENDING_PAYMENT, ZonedDateTime.now(), null, price);
    }

    public static Ticket reconstitute(TicketId id, UserId userId, EventId eventId,
                                      QrCode qrCode, TicketStatus status, ZonedDateTime purchasedAt,
                                      ZonedDateTime usedAt, BigDecimal pricePaid) {
        return new Ticket(id, userId, eventId, qrCode, status, purchasedAt, usedAt, pricePaid);
    }

    /** El pago ha ido bien: la entrada ya vale y tiene QR. */
    public void confirmPayment(QrCode qrCode) {
        if (status != TicketStatus.PENDING_PAYMENT) {
            throw new InvalidTicketStateException(status);
        }
        this.qrCode = qrCode;
        this.status = TicketStatus.PURCHASED;
        this.purchasedAt = ZonedDateTime.now();
    }

    public void markAsUsed() {
        if (status == TicketStatus.USED) {
            throw new TicketAlreadyUsedException();
        }
        if (status != TicketStatus.PURCHASED) {
            throw new InvalidTicketStateException(status);
        }
        this.status = TicketStatus.USED;
        this.usedAt = ZonedDateTime.now();
    }

    public void cancel() {
        if (status == TicketStatus.USED || status == TicketStatus.CANCELLED) {
            throw new InvalidTicketStateException(status);
        }
        this.status = TicketStatus.CANCELLED;
    }

    public TicketId getId() { return id; }
    public UserId getUserId() { return userId; }
    public EventId getEventId() { return eventId; }
    public QrCode getQrCode() { return qrCode; }
    public TicketStatus getStatus() { return status; }
    public ZonedDateTime getPurchasedAt() { return purchasedAt; }
    public ZonedDateTime getUsedAt() { return usedAt; }
    public BigDecimal getPricePaid() { return pricePaid; }
}
