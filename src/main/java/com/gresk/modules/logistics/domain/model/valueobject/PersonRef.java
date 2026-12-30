package com.gresk.modules.logistics.domain.model.valueobject;

import java.util.UUID;

/** Quién es: un músico del artista o alguien del equipo de la promotora. */
public record PersonRef(PersonType type, UUID personId) {

    public PersonRef {
        Texts.present(type, "Indica si es un músico o parte del equipo");
        Texts.present(personId, "Indica quién es cada persona");
    }
}
