package com.gresk.modules.event.application.port.in;

/** Da por terminados los conciertos a la venta que empezaron hace más de 8 horas. */
public interface FinishPastEventsUseCase {

    void execute();
}
