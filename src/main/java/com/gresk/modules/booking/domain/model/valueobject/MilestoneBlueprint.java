package com.gresk.modules.booking.domain.model.valueobject;

import com.gresk.modules.booking.domain.exception.InvalidBookingDataException;

/** Un hito que se quiere, antes de saber en qué fecha cae. */
public record MilestoneBlueprint(MilestoneType type, String title, int offsetDays) {

    public MilestoneBlueprint {
        if (type == null) throw new InvalidBookingDataException("Indica el tipo de hito");
        if (title == null || title.isBlank()) throw new InvalidBookingDataException("Indica el título del hito");
    }
}
