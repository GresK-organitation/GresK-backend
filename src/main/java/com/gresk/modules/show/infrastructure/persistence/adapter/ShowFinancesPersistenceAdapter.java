package com.gresk.modules.show.infrastructure.persistence.adapter;

import com.gresk.modules.show.api.PlannedCostView;
import com.gresk.modules.show.api.ShowFinancesView;
import com.gresk.modules.show.domain.port.out.ShowFinancesRepository;
import com.gresk.modules.show.infrastructure.persistence.mapper.ShowEntityMapper;
import com.gresk.modules.show.infrastructure.persistence.repository.ShowFinancesJpaRepository;
import com.gresk.modules.show.infrastructure.persistence.repository.ShowFinancesJpaRepository.FinancesRow;
import com.gresk.modules.show.infrastructure.persistence.repository.ShowJpaRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShowFinancesPersistenceAdapter implements ShowFinancesRepository {

    private final ShowFinancesJpaRepository jpa;
    private final ShowJpaRepository shows;
    private final ShowEntityMapper mapper;

    @Override
    public List<ShowFinancesView> findAll(PromoterId promoterId) {
        return jpa.findAll(promoterId.value()).stream().map(ShowFinancesPersistenceAdapter::toView).toList();
    }

    @Override
    public Optional<ShowFinancesView> find(UUID showId, PromoterId promoterId) {
        return jpa.find(showId, promoterId.value()).map(ShowFinancesPersistenceAdapter::toView);
    }

    @Override
    @Transactional
    public void lock(UUID showId, PromoterId promoterId) {
        jpa.lock(showId, promoterId.value());
    }

    @Override
    public List<PlannedCostView> findPlannedCosts(UUID showId, PromoterId promoterId) {
        return shows.findByIdAndPromoterId(showId, promoterId.value()).map(mapper::toPlannedCosts).orElse(List.of());
    }

    private static ShowFinancesView toView(FinancesRow row) {
        return new ShowFinancesView(row.getId(), row.getName(), row.getStatus(), row.getDate(), row.getEventId(),
                row.getClosedAt() == null ? null : new ShowFinancesView.Closing(row.getAttendance() == null ? 0 : row.getAttendance(),
                        row.getRevenue(), row.getCosts(), row.getNet(), row.getClosedAt()));
    }
}
