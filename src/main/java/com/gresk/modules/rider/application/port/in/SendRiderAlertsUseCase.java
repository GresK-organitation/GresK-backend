package com.gresk.modules.rider.application.port.in;

/** Avisa una sola vez de cada concierto que empieza en menos de 72 horas con cosas obligatorias sin confirmar. */
public interface SendRiderAlertsUseCase {

    void execute();
}
