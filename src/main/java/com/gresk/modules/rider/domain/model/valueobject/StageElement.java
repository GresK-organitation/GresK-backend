package com.gresk.modules.rider.domain.model.valueobject;

import com.gresk.modules.rider.domain.exception.InvalidRiderDataException;

import java.util.UUID;

/**
 * Un elemento del plano del escenario, visto desde arriba y con el público en la parte de arriba. Se guarda como JSON con los
 * nombres de estos campos.
 */
public record StageElement(UUID elementId, StageElementType type, Double xPercent, Double yPercent, Integer rotationDegrees, String label) {

    public StageElement {
        if (elementId == null) elementId = UUID.randomUUID();
        if (type == null) throw new InvalidRiderDataException("Indica qué es cada elemento del plano");
        requirePercent(xPercent);
        requirePercent(yPercent);
        if (rotationDegrees == null) rotationDegrees = 0;
    }

    private static void requirePercent(Double value) {
        if (value == null || value < 0 || value > 100) {
            throw new InvalidRiderDataException("La posición en el plano va de 0 a 100");
        }
    }
}
