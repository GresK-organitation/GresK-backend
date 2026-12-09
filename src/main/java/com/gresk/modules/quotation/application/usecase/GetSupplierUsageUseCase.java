package com.gresk.modules.quotation.application.usecase;

import com.gresk.modules.quotation.domain.port.out.SupplierUsageQueryPort;
import com.gresk.modules.quotation.domain.port.out.SupplierUsageQueryPort.SupplierUsageLine;
import com.gresk.modules.quotation.domain.port.out.SupplierUsageQueryPort.SupplierUsageSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetSupplierUsageUseCase {

    private final SupplierUsageQueryPort usageQuery;

    @Transactional(readOnly = true)
    public List<SupplierUsageSummary> summaries(String promoterId) {
        return usageQuery.summarize(UUID.fromString(promoterId));
    }

    @Transactional(readOnly = true)
    public List<SupplierUsageLine> lines(String promoterId, String supplierId) {
        return usageQuery.linesOf(UUID.fromString(promoterId), UUID.fromString(supplierId));
    }
}
