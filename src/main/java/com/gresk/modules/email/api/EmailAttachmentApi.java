package com.gresk.modules.email.api;

import java.util.Optional;
import java.util.UUID;

/** Ficheros que llegaron en los correos de una promotora. */
public interface EmailAttachmentApi {

    /** Enlace de descarga que caduca a los pocos minutos. Falla con 404 si no es suyo y con 409 si está bloqueado por seguridad. */
    String downloadUrl(UUID attachmentId, UUID promoterId);

    /** El nombre de un fichero que llegó en un correo de esa producción. Vacío si no es de ella, es de otra promotora o está bloqueado. */
    Optional<String> findNameInShow(UUID attachmentId, UUID showId, UUID promoterId);
}
