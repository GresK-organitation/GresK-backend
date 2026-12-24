package com.gresk.modules.email.application.port.in;

/** Gmail avisa de que un buzón ha cambiado. El mismo aviso dos veces no hace nada la segunda. */
public interface HandleGmailNotificationUseCase {

    /** Vuelve enseguida: el correo se lee en segundo plano. */
    void execute(String gmailAddress, long historyId);
}
