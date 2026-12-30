package com.gresk.modules.show.application.usecase;

import com.gresk.modules.show.api.PlannedCostView;
import com.gresk.modules.show.api.ShowFinancesApi;
import com.gresk.modules.show.api.ShowFinancesView;
import com.gresk.modules.show.domain.port.out.ShowFinancesRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class ShowFinancesService implements ShowFinancesApi {

    private final ShowFinancesRepository finances;

    @Override
    public List<ShowFinancesView> findAll(UUID promoterId) {
        return finances.findAll(PromoterId.of(promoterId));
    }

    @Override
    public Optional<ShowFinancesView> find(UUID showId, UUID promoterId) {
        return finances.find(showId, PromoterId.of(promoterId));
    }

    /** Sin una transacción de quien llama, el bloqueo se soltaría al volver y no serviría de nada. */
    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void lock(UUID showId, UUID promoterId) {
        finances.lock(showId, PromoterId.of(promoterId));
    }

    @Override
    public List<PlannedCostView> findPlannedCosts(UUID showId, UUID promoterId) {
        return finances.findPlannedCosts(showId, PromoterId.of(promoterId));
    }
}
