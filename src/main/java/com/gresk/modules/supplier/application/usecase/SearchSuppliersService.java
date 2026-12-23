package com.gresk.modules.supplier.application.usecase;

import com.gresk.modules.supplier.application.port.in.SearchSuppliersUseCase;
import com.gresk.modules.supplier.domain.model.Supplier;
import com.gresk.modules.supplier.domain.model.SupplierFilter;
import com.gresk.modules.supplier.domain.port.out.SupplierRepository;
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
public class SearchSuppliersService implements SearchSuppliersUseCase {

    private final SupplierRepository suppliers;

    @Override
    public PageResult<Supplier> execute(UUID promoterId, SupplierFilter filter, PageQuery page) {
        return suppliers.findPage(PromoterId.of(promoterId), filter, page);
    }
}
