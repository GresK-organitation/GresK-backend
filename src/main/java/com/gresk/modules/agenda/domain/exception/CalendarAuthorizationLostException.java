package com.gresk.modules.agenda.domain.exception;

import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import com.gresk.shared.domain.exception.BusinessRuleException;

/** El proveedor ya no acepta nuestro permiso: caducó o lo retiraron. Solo se arregla volviendo a conectar. */
public class CalendarAuthorizationLostException extends BusinessRuleException {

    public CalendarAuthorizationLostException(CalendarProvider provider) {
        super("CALENDAR_AUTHORIZATION_LOST", provider + " ha retirado el permiso para usar el calendario");
    }
}
