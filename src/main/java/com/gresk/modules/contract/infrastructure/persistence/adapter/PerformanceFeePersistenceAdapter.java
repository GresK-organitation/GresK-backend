package com.gresk.modules.contract.infrastructure.persistence.adapter;

import com.gresk.modules.contract.api.PerformanceFeeView;
import com.gresk.modules.contract.domain.port.out.PerformanceFeeRepository;
import com.gresk.modules.contract.infrastructure.persistence.repository.PerformanceFeeJpaRepository;
import com.gresk.modules.contract.infrastructure.persistence.repository.PerformanceFeeJpaRepository.FeeRow;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PerformanceFeePersistenceAdapter implements PerformanceFeeRepository {

    private final PerformanceFeeJpaRepository jpa;

    @Override
    public List<PerformanceFeeView> findAll(PromoterId promoterId) {
        return jpa.findAll(promoterId.value()).stream().map(PerformanceFeePersistenceAdapter::toView).toList();
    }

    @Override
    public List<PerformanceFeeView> findByShow(UUID showId, UUID eventId, PromoterId promoterId) {
        return jpa.findByShow(showId, eventId, promoterId.value()).stream().map(PerformanceFeePersistenceAdapter::toView).toList();
    }

    private static PerformanceFeeView toView(FeeRow row) {
        return new PerformanceFeeView(row.getId(), row.getShowId(), row.getEventId(), row.getReferenceNumber(), row.getStatus().name(),
                row.getStatus().hasSignature(), row.getArtistName(), row.getFee(), row.getWithholdingType(), row.getWithholdingRate(),
                row.getSignedPdfKey() != null);
    }
}
