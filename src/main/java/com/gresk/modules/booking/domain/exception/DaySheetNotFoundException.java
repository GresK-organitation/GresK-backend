package com.gresk.modules.booking.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

/** La reserva todavía no tiene hoja de ruta. */
public class DaySheetNotFoundException extends NotFoundException {

    public DaySheetNotFoundException(UUID bookingId) {
        super("DAY_SHEET_NOT_FOUND", "La reserva " + bookingId + " no tiene hoja de ruta");
    }
}
