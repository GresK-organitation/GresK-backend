package com.gresk.modules.venue.domain.model.valueobject;

import com.gresk.modules.venue.domain.exception.InvalidVenueDataException;

/**
 * Un aforo modular del recinto (p.ej. "PISTA" de pie a 3000, "GRADA" sentada a 1200,
 * "REDUCIDO" con mamparas a 800). {@code code} es el identificador estable que referencia
 * un {@code Show} al elegir configuración; {@code label} es el nombre mostrado.
 */
public record CapacityConfiguration(String code, String label, CapacityLayout layout, int maxCapacity) {

    public CapacityConfiguration {
        if (code == null || code.isBlank()) {
            throw new InvalidVenueDataException("El aforo necesita un código.");
        }
        if (label == null || label.isBlank()) {
            throw new InvalidVenueDataException("El aforo necesita un nombre.");
        }
        if (layout == null) {
            throw new InvalidVenueDataException("Falta indicar si el aforo es de pie, sentado o mixto.");
        }
        if (maxCapacity < 1) {
            throw new InvalidVenueDataException("El aforo debe ser de al menos 1 persona.");
        }
        code = code.trim().toUpperCase();
    }
}
