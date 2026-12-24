package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.model.ThreadNegotiation;
import com.gresk.modules.email.domain.port.out.ThreadNegotiationRepository;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.modules.show.api.ShowApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/** Negociaciones de los hilos de una producción. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListShowNegotiationsUseCase {

    private final ThreadNegotiationRepository repository;
    private final ShowApi shows;

    public List<ThreadNegotiation> execute(UUID showId, UUID promoterId) {
        shows.get(showId, promoterId);   // 404 si no existe o es de otra promotora
        return repository.findByShowId(showId, PromoterId.of(promoterId));
    }
}
