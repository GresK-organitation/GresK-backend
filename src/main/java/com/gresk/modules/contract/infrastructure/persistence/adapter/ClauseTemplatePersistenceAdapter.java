package com.gresk.modules.contract.infrastructure.persistence.adapter;

import com.gresk.modules.contract.domain.model.ClauseTemplate;
import com.gresk.modules.contract.domain.model.ClauseTemplateId;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.port.out.ClauseTemplateRepository;
import com.gresk.modules.contract.infrastructure.persistence.entity.ClauseTemplateEntity;
import com.gresk.modules.contract.infrastructure.persistence.mapper.ClauseTemplateEntityMapper;
import com.gresk.modules.contract.infrastructure.persistence.repository.ClauseTemplateJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClauseTemplatePersistenceAdapter implements ClauseTemplateRepository {

    private final ClauseTemplateJpaRepository jpa;
    private final ClauseTemplateEntityMapper mapper;

    @Override
    @Transactional
    public ClauseTemplate save(ClauseTemplate template) {
        ClauseTemplateEntity changed = mapper.toEntity(template);
        ClauseTemplateEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<ClauseTemplate> findVisible(ClauseTemplateId id, PromoterId promoterId) {
        return jpa.findVisible(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public List<ClauseTemplate> findSystemByType(ContractType type) {
        return jpa.findSystemByType(type.name()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public PageResult<ClauseTemplate> findPage(PromoterId promoterId, ContractType type, PageQuery page) {
        Pageable pageable = Pages.toPageable(page, Sort.unsorted());
        Page<ClauseTemplateEntity> found = type == null
                ? jpa.findOwn(promoterId.value(), pageable)
                : jpa.findOffered(promoterId.value(), type.name(), pageable);
        return Pages.toResult(found, page, mapper::toDomain);
    }
}
