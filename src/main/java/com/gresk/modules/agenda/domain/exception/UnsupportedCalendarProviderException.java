package com.gresk.modules.agenda.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** Ese proveedor no existe, o está sin configurar en este entorno. */
public class UnsupportedCalendarProviderException extends BusinessRuleException {

    public UnsupportedCalendarProviderException(String provider) {
        super("UNSUPPORTED_CALENDAR_PROVIDER", "No se puede conectar el calendario " + provider);
    }
}
