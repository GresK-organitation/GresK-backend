package com.gresk.modules.agenda.application.port.in;

public interface SendRemindersUseCase {

    /** Avisa por email de lo que está a punto de empezar. */
    void execute();
}
