package com.gresk.modules.finance.domain.model;

import com.gresk.modules.finance.domain.exception.InvalidSettlementStatusTransitionException;
import com.gresk.modules.finance.domain.model.valueobject.DealTerms;
import com.gresk.modules.finance.domain.model.valueobject.SettlementArtist;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import lombok.Getter;

import java.time.Instant;

/**
 * Cómo se va a repartir la taquilla con un artista. Copia los datos del contrato del día en que se crea: si el contrato cambia después,
 * el acuerdo no. Solo hay uno activo por contrato.
 */
@Getter
public final class SettlementAgreement {

    private final SettlementAgreementId id;
    private final PromoterId promoterId;
    private final ContractId contractId;
    private final EventId eventId;
    private final DealTerms terms;
    private final Money contractFee;
    private final SettlementArtist artist;
    private final Instant createdAt;
    private SettlementAgreementStatus status;

    private SettlementAgreement(SettlementAgreementId id, PromoterId promoterId, ContractId contractId, EventId eventId, DealTerms terms, Money contractFee,
                                SettlementArtist artist, Instant createdAt, SettlementAgreementStatus status) {
        this.id = id;
        this.promoterId = promoterId;
        this.contractId = contractId;
        this.eventId = eventId;
        this.terms = terms;
        this.contractFee = contractFee;
        this.artist = artist;
        this.createdAt = createdAt;
        this.status = status;
    }

    public static SettlementAgreement create(PromoterId promoterId, ContractId contractId, EventId eventId, DealTerms terms, Money contractFee,
                                             SettlementArtist artist) {
        return new SettlementAgreement(SettlementAgreementId.generate(), promoterId, contractId, eventId, terms, contractFee, artist, Instant.now(),
                SettlementAgreementStatus.ACTIVE);
    }

    public static SettlementAgreement reconstitute(SettlementAgreementId id, PromoterId promoterId, ContractId contractId, EventId eventId, DealTerms terms,
                                                   Money contractFee, SettlementArtist artist, Instant createdAt, SettlementAgreementStatus status) {
        return new SettlementAgreement(id, promoterId, contractId, eventId, terms, contractFee, artist, createdAt, status);
    }

    public void voidAgreement() {
        requireActive();
        status = SettlementAgreementStatus.VOIDED;
    }

    public void requireActive() {
        if (status != SettlementAgreementStatus.ACTIVE) throw new InvalidSettlementStatusTransitionException("Este acuerdo está anulado.");
    }
}
