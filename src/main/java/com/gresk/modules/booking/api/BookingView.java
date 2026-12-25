package com.gresk.modules.booking.api;

import java.time.Instant;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

/**
 * Una reserva de fecha, en lo que importa fuera de su módulo.
 *
 * @param daySheet la hoja de ruta por orden de hora; vacía si no la tiene
 */
public record BookingView(UUID id, String venueName, String venueCity, Instant eventDate, List<DaySheetLine> daySheet) {

    public BookingView {
        daySheet = List.copyOf(daySheet);
    }

    /** Una línea de la hoja de ruta, a la hora del recinto. */
    public record DaySheetLine(LocalTime time, String type, String label, String notes) {}
}
