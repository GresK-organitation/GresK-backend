package com.gresk.modules.supplier.infrastructure.persistence.adapter;

import com.gresk.modules.supplier.domain.model.CatalogOffer;
import com.gresk.modules.supplier.domain.model.Supplier;
import com.gresk.modules.supplier.domain.model.SupplierFilter;
import com.gresk.modules.supplier.domain.port.out.SupplierRepository;
import com.gresk.modules.supplier.infrastructure.persistence.entity.SupplierEntity;
import com.gresk.modules.supplier.infrastructure.persistence.mapper.SupplierEntityMapper;
import com.gresk.modules.supplier.infrastructure.persistence.repository.SupplierJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.SupplierId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupplierPersistenceAdapter implements SupplierRepository {

    private static final Sort BY_NAME = Sort.by("name", "id");

    private final SupplierJpaRepository jpa;
    private final SupplierEntityMapper mapper;

    @Override
    @Transactional
    public Supplier save(Supplier supplier) {
        SupplierEntity changed = mapper.toEntity(supplier);
        SupplierEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Supplier> findById(SupplierId id, PromoterId promoterId) {
        return jpa.findByIdAndPromoterId(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public PageResult<Supplier> findPage(PromoterId promoterId, SupplierFilter filter, PageQuery page) {
        return Pages.toResult(jpa.search(promoterId.value(), filter.category(), filter.city(), filter.activeOnly(), Pages.toPageable(page, BY_NAME)),
                page, mapper::toDomain);
    }

    @Override
    public List<CatalogOffer> findOffersByPrice(PromoterId promoterId, String currency) {
        return jpa.findOffersByPrice(promoterId.value(), currency).stream().map(mapper::toOffer).toList();
    }
}
