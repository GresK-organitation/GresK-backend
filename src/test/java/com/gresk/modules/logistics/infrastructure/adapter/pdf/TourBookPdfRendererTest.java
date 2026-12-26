package com.gresk.modules.logistics.infrastructure.adapter.pdf;

import com.gresk.modules.booking.domain.model.valueobject.DaySheetItemType;
import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.TourBook;
import com.gresk.modules.logistics.domain.model.Trips;
import com.gresk.modules.logistics.domain.model.valueobject.EmergencyContact;
import com.gresk.modules.logistics.domain.model.valueobject.HotelStay;
import com.gresk.modules.logistics.domain.model.valueobject.PoiCategory;
import com.gresk.modules.logistics.domain.model.valueobject.PointOfInterest;
import com.gresk.shared.domain.valueobject.IdentityDocumentType;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TourBookPdfRendererTest {

    private final TourBookPdfRenderer renderer = new TourBookPdfRenderer();
    private final Tour tour = Trips.tour(UUID.randomUUID());

    @Test
    void pintaElLibroEntero() throws IOException {
        tour.replaceReferenceData(List.of(new EmergencyContact("Zoe", "Tour manager", "600", null)),
                List.of(new PointOfInterest("Farmacia Sol", PoiCategory.PHARMACY, "Calle 2", null, null)));
        TourBook.Day full = new TourBook.Day(Trips.START, "Apolo", "Barcelona",
                List.of(new TourBook.ScheduleLine(LocalTime.of(18, 30), "SOUNDCHECK", "Prueba", "Puntual")),
                List.of(new TourBook.Transport(Trips.trip(Instant.parse("2027-03-01T08:00:00Z"), null), List.of("Ana"))), Trips.stay());
        TourBook.Day empty = new TourBook.Day(Trips.END, "Sala", null, List.of(), List.of(), new HotelStay("Mar", null, Trips.START, Trips.END));
        String text = textOf(new TourBook(tour, List.of(new TourBook.DocumentAlert("Leo", IdentityDocumentType.PASSPORT, Trips.END)), List.of(full, empty)));
        assertThat(text).contains("Gira", "01/03/2027", "Leo", "10/03/2027", "Apolo, Barcelona", "18:30", "Prueba (Puntual)", "Iberia", "Hotel",
                "Zoe", "Farmacia Sol", "Mar");
        assertThat(text).contains("Vuelo", "09:00 Madrid", "Prueba de sonido", "Pasaporte")
                .doesNotContain("FLIGHT", "SOUNDCHECK", "PASSPORT", "PHARMACY");
    }

    @Test
    void unViajeDeNoche_llevaLaFechaDelOtroDia() {
        var overnight = new TourBook.Transport(Trips.trip(Instant.parse("2027-03-01T21:30:00Z"), Instant.parse("2027-03-02T05:00:00Z")), List.of());
        TourBook.Day departure = new TourBook.Day(LocalDate.of(2027, 3, 1), "Apolo", null, List.of(), List.of(overnight), null);
        TourBook.Day arrival = new TourBook.Day(LocalDate.of(2027, 3, 2), "Sala", null, List.of(), List.of(overnight), null);

        assertThat(TourBookHtml.of(new TourBook(tour, List.of(), List.of(departure))))
                .contains("<strong>22:30</strong> Madrid", "<strong>02/03 06:00</strong> Girona");
        assertThat(TourBookHtml.of(new TourBook(tour, List.of(), List.of(arrival))))
                .contains("<strong>01/03 22:30</strong> Madrid", "<strong>06:00</strong> Girona");
    }

    @ParameterizedTest
    @EnumSource(DaySheetItemType.class)
    void todoLoDeLaHojaDeRutaTieneNombreEnEspanol(DaySheetItemType type) {
        assertThat(TourBookLabels.ofSchedule(type.name())).isNotEqualTo(type.name());
    }

    @Test
    void loQueSeEscribe_esTexto_nuncaMarcado() throws IOException {
        tour.replaceReferenceData(List.of(new EmergencyContact("<img src=\"file:///etc/passwd\"/>R&B \u0001 <b>x", null, "600", null)), List.of());
        TourBook book = new TourBook(tour, List.of(), List.of());
        assertThat(TourBookHtml.of(book)).doesNotContain("<img", "<b>");
        assertThat(textOf(book)).contains("<img src=", "R&B", "<b>x");
    }

    private String textOf(TourBook book) throws IOException {
        PdfReader reader = new PdfReader(renderer.render(book));
        StringBuilder text = new StringBuilder();
        PdfTextExtractor extractor = new PdfTextExtractor(reader);
        for (int page = 1; page <= reader.getNumberOfPages(); page++) text.append(extractor.getTextFromPage(page)).append('\n');
        reader.close();
        return text.toString().replaceAll("\\s+", " ");
    }
}
