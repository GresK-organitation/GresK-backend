package com.gresk.shared.domain.port.out;

/** Avisos automáticos de la plataforma, enviados desde la cuenta de GresK y no desde el Gmail de la promotora. */
public interface SystemEmailPort {

    /** Falla con {@code MailException} si el servidor de correo no lo acepta. */
    void send(String to, String subject, String body);
}
