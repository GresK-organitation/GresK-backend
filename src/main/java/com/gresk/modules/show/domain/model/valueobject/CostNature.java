package com.gresk.modules.show.domain.model.valueobject;

public enum CostNature {
    /** No varía con la asistencia: alquiler de sala, caché, marketing... */
    FIXED,
    /** Por cada asistente: comisión de la entrada, pulsera... */
    VARIABLE_PER_ATTENDEE
}
