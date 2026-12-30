package com.gresk.modules.agenda.application.port.in;

public interface RenewCalendarWatchesUseCase {

    /** Abre los canales que faltan y renueva los que están a punto de caducar. */
    void execute();
}
