package com.gresk.modules.logistics.domain.model.valueobject;

import com.gresk.modules.logistics.domain.exception.InvalidLogisticsDataException;
import com.gresk.shared.domain.valueobject.Money;

/** Cuántas habitaciones de un tipo se han contratado y a cuánto la noche. */
public record RoomAllotment(RoomType roomType, int quantity, Money costPerNight) {

    public RoomAllotment {
        Texts.present(roomType, "Indica el tipo de cada habitación");
        if (quantity < 0) throw new InvalidLogisticsDataException("No puede haber menos de cero habitaciones");
        Texts.present(costPerNight, "Indica el precio por noche");
    }
}
