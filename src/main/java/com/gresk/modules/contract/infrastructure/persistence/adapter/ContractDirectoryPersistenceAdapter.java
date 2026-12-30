package com.gresk.modules.contract.infrastructure.persistence.adapter;

import com.gresk.modules.contract.api.ContractSummaryView;
import com.gresk.modules.contract.domain.port.out.ContractDirectoryRepository;
import com.gresk.modules.contract.infrastructure.persistence.repository.ContractDirectoryJpaRepository;
import com.gresk.shared.domain.LinkStatus;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.infrastructure.persistence.LikePattern;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContractDirectoryPersistenceAdapter implements ContractDirectoryRepository {

    private final ContractDirectoryJpaRepository jpa;

    @Override
    public List<ContractSummaryView> findByShow(UUID showId, UUID eventId, PromoterId promoterId) {
        return jpa.findByShow(showId, eventId, promoterId.value());
    }

    @Override
    public List<ContractSummaryView> findUnassigned(PromoterId promoterId, int limit) {
        return jpa.findUnassigned(promoterId.value(), Limit.of(limit));
    }

    @Override
    public int countUnassigned(PromoterId promoterId) {
        return jpa.countByPromoterIdAndLinkStatus(promoterId.value(), LinkStatus.UNASSIGNED);
    }

    @Override
    public List<ContractSummaryView> search(PromoterId promoterId, String text, int limit) {
        return jpa.search(promoterId.value(), LikePattern.contains(text), Limit.of(limit));
    }
}
