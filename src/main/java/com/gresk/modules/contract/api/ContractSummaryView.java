package com.gresk.modules.contract.api;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Un contrato en una línea.
 *
 * @param type             el nombre de su tipo, por ejemplo {@code PERFORMANCE}
 * @param status           el nombre de su estado, por ejemplo {@code SIGNED}
 * @param counterpartyName {@code null} si no se ha indicado
 * @param fee              caché pactado; {@code null} si no se ha indicado
 */
public record ContractSummaryView(UUID id, String referenceNumber, String type, String status, String counterpartyName, BigDecimal fee,
                                  String currency) {

    public boolean signed() {
        return "SIGNED".equals(status);
    }
}
