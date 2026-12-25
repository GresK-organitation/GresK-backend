package com.gresk.modules.email.application.port.in;

import java.util.UUID;

/** Clasifica un correo recibido y guarda lo que se saca de él. No falla si la IA falla: el correo queda pendiente de otro intento. */
public interface ProcessEmailUseCase {

    /** Cómo ha acabado el intento. */
    enum Outcome {
        CLASSIFIED,
        /** Se volverá a intentar, o ya no quedan intentos. */
        FAILED,
        /** Ya estaba clasificado o lo está haciendo otro. */
        SKIPPED
    }

    Outcome execute(UUID emailId);
}
