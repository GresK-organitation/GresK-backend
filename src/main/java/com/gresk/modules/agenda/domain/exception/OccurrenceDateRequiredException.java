package com.gresk.modules.agenda.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

/** Para cambiar solo una parte de una serie hay que decir desde qué repetición. */
public class OccurrenceDateRequiredException extends ValidationException {

    public OccurrenceDateRequiredException() {
        super("OCCURRENCE_DATE_REQUIRED", "Falta la fecha de la repetición que se quiere cambiar");
    }
}
