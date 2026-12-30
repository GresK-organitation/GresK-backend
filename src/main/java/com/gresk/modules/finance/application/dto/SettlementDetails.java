package com.gresk.modules.finance.application.dto;

import com.gresk.modules.event.api.EventView;
import com.gresk.modules.finance.domain.model.Settlement;
import com.gresk.modules.finance.domain.model.SettlementAgreement;
import com.gresk.modules.finance.domain.model.SettlementStatus;
import com.gresk.shared.domain.valueobject.Money;

/**
 * Una liquidación con el acuerdo y el concierto de los que sale.
 *
 * @param paid lo que ya se ha pagado al artista por ese contrato, antes de retenciones
 */
public record SettlementDetails(Settlement settlement, SettlementAgreement agreement, EventView event, Money paid) {

    /** Lo que se le ha pagado de más, que tendrá que devolver. Cero en una anulada, que ya no dice cuánto le toca. */
    public Money overpaid() {
        Money payable = settlement.artistPayable();
        boolean inFavour = settlement.getStatus() != SettlementStatus.VOIDED && paid.isGreaterThan(payable);
        return inFavour ? paid.subtract(payable) : Money.zero(payable.currency());
    }
}
