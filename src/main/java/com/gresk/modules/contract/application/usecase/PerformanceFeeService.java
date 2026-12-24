package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.api.PerformanceFeeApi;
import com.gresk.modules.contract.api.PerformanceFeeView;
import com.gresk.modules.contract.domain.port.out.PerformanceFeeRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class PerformanceFeeService implements PerformanceFeeApi {

    private final PerformanceFeeRepository fees;

    @Override
    public List<PerformanceFeeView> findAll(UUID promoterId) {
        return fees.findAll(PromoterId.of(promoterId));
    }

    @Override
    public List<PerformanceFeeView> findByShow(UUID showId, UUID eventId, UUID promoterId) {
        return fees.findByShow(showId, eventId, PromoterId.of(promoterId));
    }
}
