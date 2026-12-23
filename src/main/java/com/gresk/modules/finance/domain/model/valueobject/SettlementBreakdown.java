package com.gresk.modules.finance.domain.model.valueobject;

import com.gresk.shared.domain.valueobject.Money;

/**
 * De dónde sale lo que se paga al artista.
 *
 * @param netBoxOffice                {@code grossBoxOffice − ticketingCommissionDeducted}
 * @param ticketingCommissionDeducted nunca más que la taquilla
 * @param guaranteedComponent         {@code null} si el acuerdo no garantiza nada
 * @param percentageComponent         {@code null} si el acuerdo no lleva porcentaje
 */
public record SettlementBreakdown(SettlementDealType dealType, Money grossBoxOffice, Money netBoxOffice, Money ticketingCommissionDeducted,
                                  Money guaranteedComponent, Money percentageComponent, Money artistPayable) {}
