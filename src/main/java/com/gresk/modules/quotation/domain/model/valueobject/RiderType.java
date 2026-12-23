package com.gresk.modules.quotation.domain.model.valueobject;

import com.gresk.modules.rider.api.RiderItemCategory;

/** Apartado del rider del que sale una línea. */
public enum RiderType {
    TECHNICAL,
    HOSPITALITY;

    public static RiderType of(RiderItemCategory category) {
        return category.isHospitality() ? HOSPITALITY : TECHNICAL;
    }
}
