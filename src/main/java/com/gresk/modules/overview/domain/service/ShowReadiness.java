package com.gresk.modules.overview.domain.service;

import java.util.ArrayList;
import java.util.List;

/**
 * Qué le falta a una producción para dar el siguiente paso. Es solo informativo: el backend no
 * bloquea transiciones por esto (una promotora puede confirmar por teléfono antes de firmar), pero
 * la interfaz puede avisar con motivo claro.
 */
public final class ShowReadiness {

    /** @param required si no lo es, solo conviene tenerlo: por ejemplo, el contrato firmado */
    public record Requirement(String key, String label, boolean done, boolean required) {}

    /** @param nextStatus {@code null} si ya no hay siguiente paso */
    public record Result(String nextStatus, List<Requirement> requirements) {}

    /** Datos mínimos de la producción y de lo vinculado a ella. */
    public record Facts(String status, boolean hasDate, boolean hasVenue, boolean hasListing,
                        boolean hasSignedContract, boolean hasRiderChecklist) {}

    private ShowReadiness() {}

    public static Result evaluate(Facts f) {
        String next = nextStatus(f.status());
        if (next == null) return new Result(null, List.of());

        List<Requirement> r = new ArrayList<>();
        switch (next) {
            case "CONFIRMADO" -> {
                r.add(new Requirement("date", "Fecha del show", f.hasDate(), true));
                r.add(new Requirement("venue", "Recinto y aforo", f.hasVenue(), true));
                r.add(new Requirement("signedContract", "Contrato firmado con el artista", f.hasSignedContract(), false));
            }
            case "EN_VENTA" -> {
                r.add(new Requirement("venue", "Recinto y aforo", f.hasVenue(), true));
                r.add(new Requirement("listing", "Ficha pública completa", f.hasListing(), true));
                r.add(new Requirement("signedContract", "Contrato firmado con el artista", f.hasSignedContract(), false));
                r.add(new Requirement("rider", "Rider técnico vinculado", f.hasRiderChecklist(), false));
            }
            default -> { }
        }
        return new Result(next, r);
    }

    static String nextStatus(String status) {
        if (status == null) return null;
        return switch (status) {
            case "BORRADOR", "OPCION_HOLD" -> "CONFIRMADO";
            case "CONFIRMADO"              -> "EN_VENTA";
            case "EN_VENTA"                -> "EN_EJECUCION";
            case "EN_EJECUCION"            -> "FINALIZADO";
            case "FINALIZADO"              -> "LIQUIDADO";
            default                        -> null;
        };
    }
}
