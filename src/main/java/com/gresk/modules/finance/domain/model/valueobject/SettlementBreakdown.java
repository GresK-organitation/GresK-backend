package com.gresk.modules.finance.domain.model.valueobject;

import com.gresk.shared.domain.valueobject.Money;
import java.math.BigDecimal;

/**
 * De dónde sale lo que se paga al artista.
 *
 * @param grossBoxOffice              con IVA
 * @param ticketVatRate               el IVA de la entrada, en %; cero en las liquidaciones anteriores a guardarlo
 * @param vatDeducted                 cero si el porcentaje va sobre la taquilla con IVA
 * @param ticketingCommissionDeducted nunca más que la taquilla; cero si el acuerdo no la descuenta
 * @param netBoxOffice                sobre lo que va el porcentaje: {@code grossBoxOffice − vatDeducted − ticketingCommissionDeducted}
 * @param guaranteedComponent         {@code null} si el acuerdo no garantiza nada
 * @param percentageComponent         {@code null} si el acuerdo no lleva porcentaje
 */
public record SettlementBreakdown(SettlementDealType dealType, Money grossBoxOffice, BigDecimal ticketVatRate, Money vatDeducted,
                                  Money ticketingCommissionDeducted, Money netBoxOffice, Money guaranteedComponent, Money percentageComponent,
                                  Money artistPayable) {

    /** Si se calculó con esa misma taquilla. */
    public boolean isFor(BoxOffice boxOffice) {
        return grossBoxOffice.equals(boxOffice.gross()) && ticketVatRate.compareTo(boxOffice.vatRate()) == 0;
    }
}
