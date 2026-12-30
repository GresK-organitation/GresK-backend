package com.gresk.modules.email.domain.port.out;

import com.gresk.modules.email.domain.exception.GmailNotConnectedException;
import com.gresk.modules.email.domain.exception.GmailUnavailableException;
import com.gresk.modules.email.domain.model.valueobject.GmailTokens;

/**
 * El permiso de Google para leer y enviar desde el Gmail de una promotora (OAuth). Falla con {@link GmailNotConnectedException} si Google no lo
 * acepta y con {@link GmailUnavailableException} si no contesta.
 */
public interface GmailAuthorizationPort {

    /** Página de Google en la que la promotora da el permiso. */
    String authorizationUrl(String state);

    /** Cambia por credenciales el código con el que vuelve. Solo vale una vez: no se reintenta. */
    GmailTokens exchange(String code);

    GmailTokens refresh(GmailTokens tokens);
}
