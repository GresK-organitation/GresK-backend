package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.application.dto.SettlementDetails;
import com.gresk.modules.finance.application.port.in.ListSettlementsUseCase;
import com.gresk.modules.finance.domain.model.Settlement;
import com.gresk.modules.finance.domain.port.out.SettlementRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListSettlementsService implements ListSettlementsUseCase {

    private final SettlementRepository settlements;
    private final SettlementViews views;

    @Override
    public PageResult<SettlementDetails> execute(UUID promoterId, PageQuery page) {
        PageResult<Settlement> found = settlements.findByPromoter(PromoterId.of(promoterId), page);
        return new PageResult<>(views.of(found.content(), PromoterId.of(promoterId)), page, found.total());
    }
}
