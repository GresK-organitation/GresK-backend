package com.gresk.modules.booking.domain.model.valueobject;

import com.gresk.modules.booking.domain.exception.InvalidBookingDataException;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/** La hoja de ruta del día del concierto, por orden de hora. */
public record DaySheet(LocalDate showDate, List<DaySheetEntry> entries) {

    public DaySheet {
        if (showDate == null) throw new InvalidBookingDataException("Indica el día de la hoja de ruta");
        entries = entries == null ? List.of() : entries.stream().sorted(Comparator.comparing(DaySheetEntry::time)).toList();
    }
}
