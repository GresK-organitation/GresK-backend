package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** Mientras se venden entradas la taquilla cambia: la liquidación solo es una simulación. */
public class SettlementBeforeEventException extends BusinessRuleException {

    public SettlementBeforeEventException() {
        super("SETTLEMENT_BEFORE_EVENT", "Todavía se venden entradas. Podrás aprobar la liquidación cuando empiece el concierto.");
    }
}
