package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.api.ContractDirectoryApi;
import com.gresk.modules.contract.api.ContractSummaryView;
import com.gresk.modules.contract.domain.port.out.ContractDirectoryRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class ContractDirectoryService implements ContractDirectoryApi {

    private final ContractDirectoryRepository contracts;

    @Override
    public List<ContractSummaryView> findByShow(UUID showId, UUID eventId, UUID promoterId) {
        return contracts.findByShow(showId, eventId, PromoterId.of(promoterId));
    }

    @Override
    public List<ContractSummaryView> findUnassigned(UUID promoterId, int limit) {
        return contracts.findUnassigned(PromoterId.of(promoterId), limit);
    }

    @Override
    public int countUnassigned(UUID promoterId) {
        return contracts.countUnassigned(PromoterId.of(promoterId));
    }

    @Override
    public List<ContractSummaryView> search(UUID promoterId, String text, int limit) {
        return contracts.search(PromoterId.of(promoterId), text, limit);
    }
}
