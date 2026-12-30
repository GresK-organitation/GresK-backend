package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

/** Lo que se aprueba tiene que ser lo que se ha visto: si la taquilla ha cambiado, primero se vuelve a calcular. */
public class SettlementOutdatedException extends ConflictException {

    public SettlementOutdatedException() {
        super("SETTLEMENT_OUTDATED", "La taquilla ha cambiado desde que calculaste esta liquidación. Vuelve a calcularla antes de aprobarla.");
    }
}
