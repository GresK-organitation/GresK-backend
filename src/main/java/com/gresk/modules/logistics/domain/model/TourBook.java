package com.gresk.modules.logistics.domain.model;

import com.gresk.modules.logistics.domain.model.valueobject.HotelStay;
import com.gresk.modules.logistics.domain.model.valueobject.ItinerarySegment;
import com.gresk.shared.domain.valueobject.IdentityDocumentType;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** El libro de gira: todo lo que hace falta saber, día a día. Se compone en cada consulta y no se guarda. */
public record TourBook(Tour tour, List<DocumentAlert> documentAlerts, List<Day> days) {

    /** Alguien del grupo tiene un documento que caduca antes de que acabe la gira, o ese mismo día. */
    public record DocumentAlert(String travelerName, IdentityDocumentType documentType, LocalDate expiryDate) {}

    /** @param hotel dónde se duerme esa noche; {@code null} si no hay ninguno */
    public record Day(LocalDate date, String venueName, String venueCity, List<ScheduleLine> schedule, List<Transport> transport,
                      HotelStay hotel) {}

    /** Una línea de la hoja de ruta de la reserva, a la hora del recinto. */
    public record ScheduleLine(LocalTime time, String type, String label, String notes) {}

    public record Transport(ItinerarySegment segment, List<String> travelerNames) {}
}
