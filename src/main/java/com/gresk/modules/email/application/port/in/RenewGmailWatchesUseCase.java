package com.gresk.modules.email.application.port.in;

/** Gmail deja de avisar a los siete días si no se le vuelve a pedir. */
public interface RenewGmailWatchesUseCase {

    void execute();
}
