package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** Sin saber la comisión de venta, el artista cobraría de más: no se da por cero en silencio. */
public class TicketingCommissionMissingException extends BusinessRuleException {

    public TicketingCommissionMissingException() {
        super("TICKETING_COMMISSION_MISSING", "Falta la comisión de venta de entradas. Escribe cuánto te cobran, o 0 si no pagas ninguna.");
    }
}
