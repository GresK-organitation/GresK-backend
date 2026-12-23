package com.gresk.modules.booking.domain.model.valueobject;

import com.gresk.modules.booking.domain.exception.InvalidBookingDataException;

import java.time.LocalTime;

/** Una línea de la hoja de ruta: carga, prueba de sonido, puertas... La hora es la del recinto. */
public record DaySheetEntry(LocalTime time, DaySheetItemType type, String label, String notes) {

    public DaySheetEntry {
        if (time == null) throw new InvalidBookingDataException("Indica la hora");
        if (type == null) throw new InvalidBookingDataException("Indica de qué es la línea");
        if (label == null || label.isBlank()) throw new InvalidBookingDataException("Indica qué se hace a esa hora");
    }
}
