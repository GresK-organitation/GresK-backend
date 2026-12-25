package com.gresk.modules.email.application.port.in;

import java.util.UUID;

/** Empieza a conectar el Gmail de una promotora. */
public interface StartGmailConnectionUseCase {

    /** @return la página de Google en la que da el permiso */
    String execute(UUID promoterId);
}
