package com.gresk.modules.email.infrastructure.persistence.adapter;

import com.gresk.modules.email.domain.model.ThreadLink;
import com.gresk.modules.email.domain.port.out.EventLinkerPort;
import com.gresk.modules.email.infrastructure.persistence.repository.EmailMessageJpaRepository;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Vincula correos por señal de hilo: si otro correo del mismo hilo ya está vinculado
 * (a una producción, a una ficha pública o a ambas), el nuevo pertenece al mismo sitio.
 * Un hilo marcado "general" o sin asignar no aporta vínculo.
 */
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaEventLinkerAdapter implements EventLinkerPort {

    private final EmailMessageJpaRepository repo;

    @Override
    public Optional<ThreadLink> findLinkForThread(PromoterId promoterId, String threadIdExternal) {
        if (threadIdExternal == null || threadIdExternal.isBlank()) {
            return Optional.empty();
        }
        return repo.findLinkedInThread(promoterId.value(), threadIdExternal,
                        org.springframework.data.domain.PageRequest.of(0, 1))
                .stream().findFirst()
                .map(e -> new ThreadLink(e.getShowId(), e.getEventId()));
    }
}
