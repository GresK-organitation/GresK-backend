package com.gresk.modules.rider.domain.model.valueobject;

import com.gresk.modules.rider.api.RiderItemCategory;
import com.gresk.modules.rider.domain.exception.InvalidRiderDataException;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Lo que se pide en un ítem del rider.
 *
 * @param attributes detalles libres, como marca o modelo; los que no tienen valor se descartan
 */
public record LineItemRequest(RiderItemCategory category, String description, int quantity, boolean required,
                              Map<String, String> attributes, String notes) {

    public LineItemRequest {
        if (category == null) throw new InvalidRiderDataException("Indica de qué tipo es el ítem");
        if (description == null || description.isBlank()) throw new InvalidRiderDataException("Describe qué se necesita");
        if (quantity <= 0) throw new InvalidRiderDataException("La cantidad tiene que ser al menos 1");
        attributes = attributes == null ? Map.of() : attributes.entrySet().stream().filter(entry -> entry.getValue() != null)
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    /** Se pide la misma cosa, aunque cambien la cantidad o los detalles. */
    public boolean asksForSameThing(LineItemRequest other) {
        return category == other.category && description.equals(other.description);
    }
}
