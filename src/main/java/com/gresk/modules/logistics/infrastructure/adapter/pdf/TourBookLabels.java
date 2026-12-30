package com.gresk.modules.logistics.infrastructure.adapter.pdf;

import com.gresk.modules.logistics.domain.model.valueobject.PoiCategory;
import com.gresk.modules.logistics.domain.model.valueobject.SegmentType;
import com.gresk.shared.domain.valueobject.IdentityDocumentType;

/** Los nombres que se leen en el libro de gira, los mismos que en la web. */
final class TourBookLabels {

    private TourBookLabels() {}

    static String of(SegmentType type) {
        return switch (type) {
            case FLIGHT -> "Vuelo";
            case TRAIN -> "Tren";
            case GROUND_TRANSPORT -> "Carretera";
        };
    }

    static String of(PoiCategory category) {
        return switch (category) {
            case RESTAURANT -> "Restaurante";
            case PHARMACY -> "Farmacia";
            case HOSPITAL -> "Hospital";
            case LAUNDRY -> "Lavandería";
            case OTHER -> "Otro";
        };
    }

    static String of(IdentityDocumentType type) {
        return switch (type) {
            case NATIONAL_ID -> "DNI";
            case PASSPORT -> "Pasaporte";
            case WORK_VISA -> "Visado de trabajo";
            case RESIDENCE_PERMIT -> "Permiso de residencia";
        };
    }

    /** El tipo llega como texto desde {@code booking}: uno que no se conozca se enseña tal cual. */
    static String ofSchedule(String type) {
        return switch (type) {
            case "LOAD_IN" -> "Montaje";
            case "SOUNDCHECK" -> "Prueba de sonido";
            case "CATERING" -> "Comida";
            case "DOORS" -> "Puertas";
            case "SUPPORT_SET" -> "Telonero";
            case "HEADLINE_SET" -> "Concierto";
            case "CURFEW" -> "Hora límite";
            case "LOAD_OUT" -> "Desmontaje";
            case "CUSTOM" -> "Otro";
            default -> type;
        };
    }
}
