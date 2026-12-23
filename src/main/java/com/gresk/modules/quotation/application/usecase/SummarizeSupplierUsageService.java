package com.gresk.modules.quotation.application.usecase;

import com.gresk.modules.quotation.application.port.in.SummarizeSupplierUsageUseCase;
import com.gresk.modules.quotation.domain.model.SupplierUsageSummary;
import com.gresk.modules.quotation.domain.port.out.SupplierUsageQueryPort;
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
public class SummarizeSupplierUsageService implements SummarizeSupplierUsageUseCase {

    private final SupplierUsageQueryPort usage;

    @Override
    public PageResult<SupplierUsageSummary> execute(UUID promoterId, PageQuery page) {
        return usage.summarize(PromoterId.of(promoterId), page);
    }
}
