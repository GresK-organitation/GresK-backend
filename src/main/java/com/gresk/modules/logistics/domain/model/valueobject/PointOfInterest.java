package com.gresk.modules.logistics.domain.model.valueobject;

import com.gresk.shared.domain.valueobject.Coordinates;

/** Un sitio útil para el libro de gira: restaurante concertado, farmacia, hospital... @param coordinates {@code null} si no se han puesto */
public record PointOfInterest(String name, PoiCategory category, String address, Coordinates coordinates, String notes) {

    public PointOfInterest {
        name = Texts.required(name, "Indica el nombre de cada sitio");
        Texts.present(category, "Indica qué es cada sitio");
        address = Texts.optional(address);
        notes = Texts.optional(notes);
    }
}
