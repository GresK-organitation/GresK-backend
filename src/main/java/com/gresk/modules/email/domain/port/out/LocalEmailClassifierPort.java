package com.gresk.modules.email.domain.port.out;

import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.valueobject.ClassificationResult;

import java.util.Optional;

/** Modelo local (Ollama): solo clasifica y no cuesta nada. */
public interface LocalEmailClassifierPort {

    /** Vacío si el modelo no está disponible o no se entiende lo que dice: no es un error, se pasa a la capa siguiente. */
    Optional<ClassificationResult> classify(EmailMessage email);
}
