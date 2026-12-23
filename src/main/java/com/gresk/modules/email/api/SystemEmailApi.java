package com.gresk.modules.email.api;

/** Avisos automáticos de la plataforma, enviados desde la cuenta de GresK (no desde el Gmail de la promotora). */
public interface SystemEmailApi {

    /** Falla con {@code MailException} si el servidor de correo no lo acepta. */
    void send(String to, String subject, String body);
}
