package com.gresk.modules.rider.infrastructure.adapter.pdf;

import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.modules.rider.domain.model.RiderLineItem;
import com.gresk.modules.rider.domain.model.valueobject.RiderSheet;
import com.gresk.modules.rider.domain.model.valueobject.SoundCheck;
import com.gresk.modules.rider.domain.model.valueobject.StageDimensions;
import com.gresk.modules.rider.domain.port.out.RiderPdfRendererPort;
import com.gresk.modules.rider.infrastructure.adapter.pdf.RiderPdfLayout.Style;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Decide qué lleva el PDF de un rider y en qué orden. Cómo se ve cada pieza es cosa de {@link RiderPdfLayout}. */
@Component
public class RiderPdfRenderer implements RiderPdfRendererPort {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy").withZone(ZoneId.of("Europe/Madrid"));

    @Override
    public byte[] render(Rider rider, String artistName, byte[] logo) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream(); RiderPdfLayout page = new RiderPdfLayout(out)) {
            if (logo != null) page.logo(logo);
            page.header(artistName != null ? artistName : "Rider", rider.getSheet().name(), "Actualizado: " + DATE.format(rider.getUpdatedAt()));
            technical(page, rider);
            hospitality(page, rider);
            page.close();
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("No se ha podido generar el PDF del rider " + rider.getId(), e);
        }
    }

    private static void technical(RiderPdfLayout page, Rider rider) {
        RiderSheet sheet = rider.getSheet();
        page.section("Técnico");
        items(page, rider.getLineItems().stream().filter(item -> !item.request().category().isHospitality()).toList());
        page.subsection("Escenario");
        stage(page, sheet.stageDimensions());
        if (!sheet.stageElements().isEmpty()) page.stagePlot(sheet.stageElements(), RiderPdfTexts::label);
        page.subsection("Prueba de sonido");
        soundCheck(page, sheet.soundCheck());
        if (!sheet.staff().isEmpty()) {
            page.subsection("Equipo que viaja");
            page.table(60, new float[]{1, 2}, List.of("Rol", "Nombre"), List.of(Style.NORMAL, Style.STRONG),
                    sheet.staff().stream().map(person -> List.of(person.role(), person.name())).toList());
        }
        notes(page, "Notas técnicas", sheet.additionalNotes());
    }

    private static void hospitality(RiderPdfLayout page, Rider rider) {
        List<RiderLineItem> items = rider.getLineItems().stream().filter(item -> item.request().category().isHospitality()).toList();
        String notes = rider.getSheet().hospitalityNotes();
        if (items.isEmpty() && notes == null) return;
        page.section("Hospitalidad");
        if (!items.isEmpty()) items(page, items);
        notes(page, "Notas de hospitalidad", notes);
    }

    private static void items(RiderPdfLayout page, List<RiderLineItem> items) {
        if (items.isEmpty()) {
            page.hint("Sin ítems");
            return;
        }
        page.table(100, new float[]{1.4f, 4, 0.7f, 1.2f}, List.of("Categoría", "Qué se necesita", "Cant.", "Prioridad"),
                List.of(Style.SMALL, Style.NORMAL, Style.NORMAL, Style.SMALL),
                items.stream().map(item -> List.of(RiderPdfTexts.category(item.request().category()), RiderPdfTexts.detail(item),
                        String.valueOf(item.request().quantity()), item.request().required() ? "Obligatorio" : "Opcional")).toList());
    }

    private static void stage(RiderPdfLayout page, StageDimensions stage) {
        if (stage.equals(StageDimensions.UNSPECIFIED)) {
            page.hint("Sin dimensiones especificadas");
            return;
        }
        if (stage.widthMeters() != null) page.text("Ancho: " + stage.widthMeters() + " m");
        if (stage.depthMeters() != null) page.text("Fondo: " + stage.depthMeters() + " m");
        if (stage.minHeightMeters() != null) page.text("Altura mínima: " + stage.minHeightMeters() + " m");
        if (stage.powerOutlets() != null) page.text("Tomas de corriente: " + stage.powerOutlets());
        page.text("Tarima de batería: " + (stage.hasDrumRiser() ? "Sí" : "No"));
    }

    private static void soundCheck(RiderPdfLayout page, SoundCheck soundCheck) {
        if (soundCheck.isUnspecified()) page.hint("No especificado");
        if (soundCheck.durationMinutes() != null) page.text("Duración mínima: " + soundCheck.durationMinutes() + " minutos");
        if (soundCheck.notes() != null) page.text(soundCheck.notes());
    }

    private static void notes(RiderPdfLayout page, String title, String notes) {
        if (notes == null) return;
        page.subsection(title);
        page.text(notes);
    }
}
