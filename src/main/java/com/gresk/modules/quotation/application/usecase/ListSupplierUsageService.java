package com.gresk.modules.quotation.application.usecase;

import com.gresk.modules.quotation.application.port.in.ListSupplierUsageUseCase;
import com.gresk.modules.quotation.domain.model.SupplierUsageLine;
import com.gresk.modules.quotation.domain.port.out.SupplierUsageQueryPort;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.SupplierId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListSupplierUsageService implements ListSupplierUsageUseCase {

    private final SupplierUsageQueryPort usage;

    @Override
    public PageResult<SupplierUsageLine> execute(UUID supplierId, UUID promoterId, PageQuery page) {
        return usage.findLines(PromoterId.of(promoterId), SupplierId.of(supplierId), page);
    }
}
