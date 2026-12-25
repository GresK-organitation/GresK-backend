package com.gresk.modules.logistics.domain.model.valueobject;

import com.gresk.modules.logistics.domain.exception.InvalidTourException;

import java.time.LocalDate;

/** Los datos generales de una gira. */
public record TourDetails(String name, LocalDate startDate, LocalDate endDate, String notes) {

    public TourDetails {
        name = Texts.required(name, "Ponle nombre a la gira");
        Texts.present(startDate, "Indica cuándo empieza la gira");
        Texts.present(endDate, "Indica cuándo termina la gira");
        if (endDate.isBefore(startDate)) throw new InvalidTourException("La gira no puede terminar antes de empezar");
        notes = Texts.optional(notes);
    }

    /** Lo añade al final de las notas. */
    public TourDetails withNote(String note) {
        String added = Texts.optional(note);
        if (added == null) return this;
        return new TourDetails(name, startDate, endDate, notes == null ? added : notes + " | " + added);
    }
}
