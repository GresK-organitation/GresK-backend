package com.gresk.modules.email.domain.port.out;

import com.gresk.modules.email.domain.model.ThreadLink;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;

import java.util.Optional;

/**
 * Resuelve a qué producción/evento pertenece un correo a partir de señales deterministas
 * (p. ej. otro correo del mismo hilo ya vinculado).
 */
public interface EventLinkerPort {
    Optional<ThreadLink> findLinkForThread(PromoterId promoterId, String threadIdExternal);
}
