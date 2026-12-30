package com.gresk.modules.rider.infrastructure.adapter.pdf;

import com.gresk.modules.rider.api.RiderItemCategory;
import com.gresk.modules.rider.domain.model.RiderLineItem;
import com.gresk.modules.rider.domain.model.valueobject.LineItemRequest;
import com.gresk.modules.rider.domain.model.valueobject.StageElement;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Los nombres en español de lo que sale en el PDF. */
final class RiderPdfTexts {

    private RiderPdfTexts() {}

    /** Lo que se pide, con sus detalles, notas y la alternativa si está aprobada, en una línea cada cosa. */
    static String detail(RiderLineItem item) {
        LineItemRequest request = item.request();
        List<String> lines = new ArrayList<>(List.of(request.description()));
        if (!request.attributes().isEmpty()) {
            lines.add(request.attributes().entrySet().stream().sorted(Map.Entry.comparingByKey())
                    .map(attribute -> attribute(attribute.getKey()) + ": " + attribute.getValue()).collect(Collectors.joining(" · ")));
        }
        if (request.notes() != null) lines.add(request.notes());
        if (item.equivalence() != null && item.equivalence().isApproved()) {
            lines.add("Sustitución aprobada: " + item.equivalence().proposedAlternative());
        }
        return String.join("\n", lines);
    }

    static String category(RiderItemCategory category) {
        return switch (category) {
            case SOUND_PA -> "Sonido / PA";
            case MICROPHONE -> "Micrófonos";
            case BACKLINE -> "Backline";
            case LIGHTING -> "Iluminación";
            case STAGE -> "Escenario";
            case CATERING -> "Catering";
            case DRESSING_ROOM -> "Camerino";
            case DIET -> "Dieta";
            case ACCOMMODATION -> "Alojamiento";
            case TRANSPORT -> "Transporte";
            case OTHER -> "Otros";
        };
    }

    /** La etiqueta que le pusieron o, si no tiene, qué es. */
    static String label(StageElement element) {
        if (element.label() != null && !element.label().isBlank()) return element.label();
        return switch (element.type()) {
            case DRUM_KIT -> "Batería";
            case GUITAR_AMP -> "Amp guitarra";
            case BASS_AMP -> "Amp bajo";
            case VOCAL_MIC -> "Micrófono";
            case KEYBOARD -> "Teclado";
            case PIANO -> "Piano";
            case MONITOR -> "Monitor";
            case DI_BOX -> "DI";
            case STAGE_BOX -> "Stage box";
            case CUSTOM -> "Otro";
        };
    }

    private static String attribute(String key) {
        return switch (key) {
            case "brand" -> "Marca";
            case "model" -> "Modelo";
            case "channels" -> "Canales";
            case "monitorMixes" -> "Mezclas de monitor";
            default -> key;
        };
    }
}
