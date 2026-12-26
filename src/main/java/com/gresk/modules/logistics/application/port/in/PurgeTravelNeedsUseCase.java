package com.gresk.modules.logistics.application.port.in;

import java.time.LocalDate;

/** Borrar las necesidades de los viajeros (dieta, medicación, movilidad) cuando ya no hacen falta: 30 días después de la gira. */
public interface PurgeTravelNeedsUseCase {

    /** @return cuántas ha borrado */
    int execute(LocalDate today);
}
