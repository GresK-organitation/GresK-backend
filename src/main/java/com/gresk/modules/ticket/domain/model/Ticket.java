package com.gresk.modules.ticket.domain.model;

import com.gresk.modules.ticket.domain.exception.InvalidTicketStateException;
import com.gresk.modules.ticket.domain.exception.TicketAlreadyUsedException;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.TicketId;
import com.gresk.shared.domain.id.UserId;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class Ticket {

    private final TicketId id;
    private final UserId userId;
    private final EventId eventId;
    private QrCode qrCode;                // null hasta que se confirma el pago
    private TicketStatus status;
    private Instant purchasedAt;    // en PENDING_PAYMENT, cuándo se reservó la plaza
    private Instant usedAt;
    private final BigDecimal pricePaid;   // null solo en entradas importadas sin precio
    private Instant refundDueAt;    // desde cuándo hay que devolver el importe; null si no hay que hacerlo

    private Ticket(TicketId id, UserId userId, EventId eventId,
                   QrCode qrCode, TicketStatus status, Instant purchasedAt, Instant usedAt,
                   BigDecimal pricePaid, Instant refundDueAt) {
        this.id = id;
        this.userId = userId;
        this.eventId = eventId;
        this.qrCode = qrCode;
        this.status = status;
        this.purchasedAt = purchasedAt;
        this.usedAt = usedAt;
        this.pricePaid = pricePaid;
        this.refundDueAt = refundDueAt;
    }

    /** Reserva una plaza a la espera del cobro. */
    public static Ticket reserve(UUID userId, UUID eventId, BigDecimal price) {
        return new Ticket(TicketId.generate(), UserId.of(userId), new EventId(eventId), null,
                TicketStatus.PENDING_PAYMENT, Instant.now(), null, price, null);
    }

    public static Ticket reconstitute(TicketId id, UserId userId, EventId eventId,
                                      QrCode qrCode, TicketStatus status, Instant purchasedAt,
                                      Instant usedAt, BigDecimal pricePaid, Instant refundDueAt) {
        return new Ticket(id, userId, eventId, qrCode, status, purchasedAt, usedAt, pricePaid, refundDueAt);
    }

    /** El pago ha ido bien: la entrada ya vale y tiene QR. */
    public void confirmPayment(QrCode qrCode) {
        if (status != TicketStatus.PENDING_PAYMENT) {
            throw new InvalidTicketStateException(status);
        }
        this.qrCode = qrCode;
        this.status = TicketStatus.PURCHASED;
        this.purchasedAt = Instant.now();
    }

    public void markAsUsed() {
        if (status == TicketStatus.USED) {
            throw new TicketAlreadyUsedException();
        }
        if (status != TicketStatus.PURCHASED) {
            throw new InvalidTicketStateException(status);
        }
        this.status = TicketStatus.USED;
        this.usedAt = Instant.now();
    }

    public void cancel() {
        if (status == TicketStatus.USED || status == TicketStatus.CANCELLED) {
            throw new InvalidTicketStateException(status);
        }
        this.status = TicketStatus.CANCELLED;
    }

    /** El concierto se ha cancelado. Si estaba pagada, aunque ya se hubiera usado, queda por devolver. */
    public void cancelWithEvent(Instant now) {
        if (status == TicketStatus.CANCELLED) return;
        boolean free = pricePaid != null && pricePaid.signum() == 0;
        if (status.isSold() && !free) refundDueAt = now;
        status = TicketStatus.CANCELLED;
    }

    public TicketId getId() { return id; }
    public UserId getUserId() { return userId; }
    public EventId getEventId() { return eventId; }
    public QrCode getQrCode() { return qrCode; }
    public TicketStatus getStatus() { return status; }
    public Instant getPurchasedAt() { return purchasedAt; }
    public Instant getUsedAt() { return usedAt; }
    public BigDecimal getPricePaid() { return pricePaid; }
    public Instant getRefundDueAt() { return refundDueAt; }
}
