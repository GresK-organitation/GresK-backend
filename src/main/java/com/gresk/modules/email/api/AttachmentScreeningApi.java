package com.gresk.modules.email.api;

import java.util.Optional;

/** Revisión de seguridad de un fichero antes de guardarlo: formato, tamaño, contenido y antivirus. */
public interface AttachmentScreeningApi {

    /**
     * Llama al antivirus: mejor fuera de una transacción. Si no responde, falla en vez de dar el fichero por bueno.
     *
     * @param filename su extensión dice qué formato tiene que ser
     * @return por qué no se admite, en un texto para el usuario; vacío si está bien
     */
    Optional<String> findProblem(String filename, byte[] content);
}
