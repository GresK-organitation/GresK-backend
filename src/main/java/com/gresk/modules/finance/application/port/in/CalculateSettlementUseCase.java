package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.application.dto.SettlementDetails;

import java.math.BigDecimal;
import java.util.UUID;

/** Calcula la liquidación con la taquilla de ahora, o recalcula su borrador. */
public interface CalculateSettlementUseCase {

    /**
     * @param ticketingCommission lo que cobra quien vende las entradas, sin IVA; {@code null} para la que esté apuntada en los gastos
     * @throws com.gresk.modules.finance.domain.exception.TicketingCommissionMissingException si hace falta y no está apuntada
     */
    SettlementDetails execute(UUID agreementId, UUID promoterId, BigDecimal ticketingCommission);
}
