package com.gresk.modules.logistics.domain.model.valueobject;

import com.gresk.modules.logistics.domain.exception.InvalidRoomingListException;

import java.time.LocalDate;

/** Dónde se duerme y qué noches. */
public record HotelStay(String hotelName, String hotelAddress, LocalDate checkInDate, LocalDate checkOutDate) {

    public HotelStay {
        hotelName = Texts.required(hotelName, "Indica el hotel");
        hotelAddress = Texts.optional(hotelAddress);
        Texts.present(checkInDate, "Indica la fecha de entrada");
        Texts.present(checkOutDate, "Indica la fecha de salida");
        if (!checkOutDate.isAfter(checkInDate)) throw new InvalidRoomingListException("La salida tiene que ser posterior a la entrada");
    }

    /** Si se duerme ahí la noche de ese día. */
    public boolean coversNightOf(LocalDate day) {
        return !day.isBefore(checkInDate) && day.isBefore(checkOutDate);
    }
}
