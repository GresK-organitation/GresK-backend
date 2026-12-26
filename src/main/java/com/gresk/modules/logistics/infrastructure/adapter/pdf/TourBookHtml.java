package com.gresk.modules.logistics.infrastructure.adapter.pdf;

import com.gresk.modules.logistics.domain.model.TourBook;
import com.gresk.modules.logistics.domain.model.valueobject.ItinerarySegment;
import com.gresk.modules.logistics.domain.model.valueobject.TourDetails;
import org.springframework.web.util.HtmlUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Function;

/** El libro de gira en XHTML. Todo lo que escribe la promotora pasa por {@link #text}: es texto, nunca marcado. */
final class TourBookHtml {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter OTHER_DAY = DateTimeFormatter.ofPattern("dd/MM HH:mm");
    private static final String CSS = """
            body { font-family: Helvetica, Arial, sans-serif; font-size: 11px; color: #111; }
            h1 { font-size: 20px; text-align: center; margin-bottom: 2px; }
            h2 { font-size: 15px; color: #1e50a0; border-bottom: 1px solid #ccc; padding-bottom: 4px; margin-top: 18px; }
            h3 { font-size: 12px; margin-bottom: 2px; }
            table { width: 100%; border-collapse: collapse; margin-bottom: 8px; }
            td, th { border: 1px solid #ccc; padding: 3px 6px; text-align: left; font-size: 10px; }
            .subtitle { text-align: center; color: #555; margin-bottom: 12px; }
            """;

    private final StringBuilder body = new StringBuilder();

    private TourBookHtml() {}

    static String of(TourBook book) {
        TourBookHtml html = new TourBookHtml();
        TourDetails details = book.tour().getDetails();
        html.body.append("<h1>").append(text(details.name())).append("</h1><div class=\"subtitle\">")
                .append(DATE.format(details.startDate())).append(" - ").append(DATE.format(details.endDate())).append("</div>");
        html.table("<h2>Avisos de documentación</h2>", List.of("Persona", "Documento", "Caduca"), book.documentAlerts(),
                alert -> List.of(text(alert.travelerName()), TourBookLabels.of(alert.documentType()), DATE.format(alert.expiryDate())));
        book.days().forEach(html::day);
        html.table("<h2>Contactos de emergencia</h2>", List.of("Nombre", "Rol", "Teléfono"), book.tour().getEmergencyContacts(),
                contact -> List.of(text(contact.name()), text(contact.role()), text(contact.phone())));
        html.table("<h2>Restaurantes y otros puntos de interés</h2>", List.of("Nombre", "Categoría", "Dirección"),
                book.tour().getPointsOfInterest(), place -> List.of(text(place.name()), TourBookLabels.of(place.category()), text(place.address())));
        return "<html><head><style>" + CSS + "</style></head><body>" + html.body + "</body></html>";
    }

    private void day(TourBook.Day day) {
        body.append("<h2>").append(DATE.format(day.date())).append(" — ").append(text(day.venueName()));
        if (day.venueCity() != null) body.append(", ").append(text(day.venueCity()));
        body.append("</h2>");
        if (day.hotel() != null) {
            body.append("<h3>Hotel</h3><p>").append(text(day.hotel().hotelName()));
            if (day.hotel().hotelAddress() != null) body.append(" — ").append(text(day.hotel().hotelAddress()));
            body.append("</p>");
        }
        table("<h3>Horario</h3>", List.of("Hora", "Tipo", "Detalle"), day.schedule(), line -> List.of(TIME.format(line.time()), text(TourBookLabels.ofSchedule(line.type())),
                text(line.label()) + (line.notes() == null ? "" : " (" + text(line.notes()) + ")")));
        table("<h3>Transporte</h3>", List.of("Tipo", "Salida", "Llegada", "Operador", "Localizador"), day.transport(), trip -> {
            ItinerarySegment segment = trip.segment();
            return List.of(TourBookLabels.of(segment.type()), at(segment.localDeparture(), day.date()) + text(segment.departureLocation()),
                    at(segment.localArrival(), day.date()) + text(segment.arrivalLocation()),
                    text(segment.carrierOrOperator()), text(segment.confirmationReference()));
        });
    }

    /** La hora, con la fecha si no es la de ese día: un viaje de noche sale en los dos. Sin hora, nada. */
    private static String at(LocalDateTime when, LocalDate day) {
        if (when == null) return "";
        return "<strong>" + (when.toLocalDate().equals(day) ? TIME : OTHER_DAY).format(when) + "</strong> ";
    }

    /** Sin filas no se pinta nada. @param cells las celdas de una fila, ya escapadas */
    private <T> void table(String title, List<String> headers, List<T> rows, Function<T, List<String>> cells) {
        if (rows.isEmpty()) return;
        body.append(title).append("<table><tr>");
        headers.forEach(header -> body.append("<th>").append(header).append("</th>"));
        body.append("</tr>");
        for (T row : rows) {
            body.append("<tr>");
            cells.apply(row).forEach(cell -> body.append("<td>").append(cell).append("</td>"));
            body.append("</tr>");
        }
        body.append("</table>");
    }

    /** Escapado y sin caracteres de control, que no caben en un XML. */
    private static String text(String value) {
        return value == null ? "" : HtmlUtils.htmlEscape(value.replaceAll("\\p{Cntrl}", " "), "UTF-8");
    }
}
