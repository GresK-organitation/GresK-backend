package com.gresk.modules.email.application.port.in;

import java.util.UUID;

/** Clasifica un correo recibido y guarda lo que se saca de él. No falla si la IA falla: el correo queda pendiente de otro intento. */
public interface ProcessEmailUseCase {

    /** No hace nada si ya está clasificado o lo está haciendo otro. */
    void execute(UUID emailId);
}
