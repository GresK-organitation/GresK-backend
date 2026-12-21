package com.gresk.modules.ticket.domain.model;

import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.ticket.domain.exception.InvalidTicketStateException;
import com.gresk.modules.user.domain.model.UserId;

import java.math.BigDecimal;
import java.time.ZonedDateTime;

public final class Ticket {

    private final TicketId id;
    private final UserId userId;
    private final EventId eventId;
    private final QrCode qrCode;
    private TicketStatus status;
    private final ZonedDateTime purchasedAt;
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

    public static Ticket purchase(UserId userId, EventId eventId, QrCode qrCode, BigDecimal pricePaid) {
        return new Ticket(
                TicketId.generate(),
                userId,
                eventId,
                qrCode,
                TicketStatus.PURCHASED,
                ZonedDateTime.now(),
                null,
                pricePaid
        );
    }

    public static Ticket reconstitute(TicketId id, UserId userId, EventId eventId,
                                      QrCode qrCode, TicketStatus status, ZonedDateTime purchasedAt,
                                      ZonedDateTime usedAt, BigDecimal pricePaid) {
        return new Ticket(id, userId, eventId, qrCode, status, purchasedAt, usedAt, pricePaid);
    }

    public void markAsUsed() {
        if (status == TicketStatus.USED || status == TicketStatus.CANCELLED) {
            throw new InvalidTicketStateException(
                    "Cannot mark ticket as used: current status is " + status);
        }
        this.status = TicketStatus.USED;
        this.usedAt = ZonedDateTime.now();
    }

    public void cancel() {
        if (status == TicketStatus.USED) {
            throw new InvalidTicketStateException(
                    "Cannot cancel ticket: ticket has already been used");
        }
        if (status == TicketStatus.CANCELLED) {
            throw new InvalidTicketStateException(
                    "Cannot cancel ticket: ticket is already cancelled");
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
