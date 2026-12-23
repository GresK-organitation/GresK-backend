package com.gresk.modules.logistics.domain.model.valueobject;

/** Algo que hay que tener en cuenta de una persona: dieta, movilidad, medicación... Dato personal. */
public record IndividualNeed(NeedType type, String description) {

    public IndividualNeed {
        Texts.present(type, "Indica el tipo de cada necesidad");
        description = Texts.required(description, "Describe cada necesidad");
    }
}
