package com.gresk.modules.ticket.infrastructure.persistence.entity;

import com.gresk.modules.ticket.domain.model.TicketStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tickets")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class TicketEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "event_id", nullable = false, updatable = false)
    private UUID eventId;

    @Column(name = "qr_code", unique = true, length = 512)
    private String qrCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketStatus status;

    @Column(name = "purchased_at", nullable = false)
    private Instant purchasedAt;

    @Column(name = "used_at")
    private Instant usedAt;

    @Column(name = "price_paid", precision = 10, scale = 2, updatable = false)
    private BigDecimal pricePaid;

    /** Desde cuándo hay que devolver el importe. */
    @Column(name = "refund_due_at")
    private Instant refundDueAt;

    @Version
    private Long version;

    /** De una entrada solo cambian su estado, su QR y sus fechas. */
    public void update(TicketEntity changed) {
        qrCode = changed.qrCode;
        status = changed.status;
        purchasedAt = changed.purchasedAt;
        usedAt = changed.usedAt;
        refundDueAt = changed.refundDueAt;
    }
}
