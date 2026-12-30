package com.gresk.modules.rider.domain.model.valueobject;

import com.gresk.modules.rider.domain.exception.InvalidRiderDataException;

/** La prueba de sonido. Cualquiera de los dos datos puede faltar. */
public record SoundCheck(Integer durationMinutes, String notes) {

    public static final SoundCheck UNSPECIFIED = new SoundCheck(null, null);

    public SoundCheck {
        if (durationMinutes != null && durationMinutes < 0) {
            throw new InvalidRiderDataException("La prueba de sonido no puede durar menos de 0 minutos");
        }
        if (notes != null && notes.isBlank()) notes = null;
    }

    public boolean isUnspecified() {
        return durationMinutes == null && notes == null;
    }
}
