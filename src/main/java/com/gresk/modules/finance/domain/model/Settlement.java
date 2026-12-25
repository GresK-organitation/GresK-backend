package com.gresk.modules.finance.domain.model;

import com.gresk.modules.finance.domain.exception.InvalidSettlementStatusTransitionException;
import com.gresk.modules.finance.domain.model.valueobject.SettlementBreakdown;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import lombok.Getter;

import java.time.Instant;

/** Lo que le toca cobrar a un artista según su acuerdo y la taquilla. Una vez aprobada no cambia: si está mal, se anula y se calcula otra. */
@Getter
public final class Settlement {

    private final SettlementId id;
    private final SettlementAgreementId agreementId;
    private final EventId eventId;
    private final PromoterId promoterId;
    private SettlementStatus status;
    private SettlementBreakdown breakdown;
    private Instant calculatedAt;
    /** {@code null} mientras es un borrador. */
    private Instant approvedAt;

    private Settlement(SettlementId id, SettlementAgreementId agreementId, EventId eventId, PromoterId promoterId, SettlementStatus status,
                       SettlementBreakdown breakdown, Instant calculatedAt, Instant approvedAt) {
        this.id = id;
        this.agreementId = agreementId;
        this.eventId = eventId;
        this.promoterId = promoterId;
        this.status = status;
        this.breakdown = breakdown;
        this.calculatedAt = calculatedAt;
        this.approvedAt = approvedAt;
    }

    public static Settlement create(SettlementAgreement agreement, SettlementBreakdown breakdown) {
        return new Settlement(SettlementId.generate(), agreement.getId(), agreement.getEventId(), agreement.getPromoterId(), SettlementStatus.DRAFT,
                breakdown, Instant.now(), null);
    }

    public static Settlement reconstitute(SettlementId id, SettlementAgreementId agreementId, EventId eventId, PromoterId promoterId,
                                          SettlementStatus status, SettlementBreakdown breakdown, Instant calculatedAt, Instant approvedAt) {
        return new Settlement(id, agreementId, eventId, promoterId, status, breakdown, calculatedAt, approvedAt);
    }

    public Money artistPayable() {
        return breakdown.artistPayable();
    }

    public void recalculate(SettlementBreakdown changed) {
        require(SettlementStatus.DRAFT, "Solo se puede recalcular una liquidación en borrador.");
        breakdown = changed;
        calculatedAt = Instant.now();
    }

    public void approve() {
        require(SettlementStatus.DRAFT, "Solo se puede aprobar una liquidación en borrador.");
        status = SettlementStatus.APPROVED;
        approvedAt = Instant.now();
    }

    public void markPaid() {
        require(SettlementStatus.APPROVED, "Solo se puede pagar una liquidación aprobada.");
        status = SettlementStatus.PAID;
    }

    public void voidSettlement() {
        if (status == SettlementStatus.PAID) throw new InvalidSettlementStatusTransitionException("Esta liquidación ya está pagada y no se puede anular.");
        if (status == SettlementStatus.VOIDED) throw new InvalidSettlementStatusTransitionException("Esta liquidación ya está anulada.");
        status = SettlementStatus.VOIDED;
    }

    private void require(SettlementStatus expected, String message) {
        if (status != expected) throw new InvalidSettlementStatusTransitionException(message);
    }
}
