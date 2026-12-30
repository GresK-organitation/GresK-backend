package com.gresk.shared.domain.share;

/** Documento que se puede abrir con un enlace público. Guarda el token de su enlace; lo demás lo lleva {@link ShareLinks}. */
public interface Shareable {

    /** {@code null} si no se ha compartido. */
    String getShareToken();

    /** Crea el token si no lo tiene. */
    String generateShareToken();

    void revokeShareToken();
}
