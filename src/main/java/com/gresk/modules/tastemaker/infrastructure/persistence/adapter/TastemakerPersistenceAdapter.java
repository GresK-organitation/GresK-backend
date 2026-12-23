package com.gresk.modules.tastemaker.infrastructure.persistence.adapter;

import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.model.TastemakerStatus;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerRepository;
import com.gresk.modules.tastemaker.infrastructure.persistence.entity.TastemakerProfileEntity;
import com.gresk.modules.tastemaker.infrastructure.persistence.mapper.TastemakerEntityMapper;
import com.gresk.modules.tastemaker.infrastructure.persistence.repository.TastemakerProfileJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TastemakerPersistenceAdapter implements TastemakerRepository {

    private static final Sort LATEST_FIRST = Sort.by("createdAt", "id").descending();

    private final TastemakerProfileJpaRepository jpa;
    private final TastemakerEntityMapper mapper;

    @Override
    @Transactional
    public TastemakerProfile save(TastemakerProfile tastemaker) {
        TastemakerProfileEntity changed = mapper.toEntity(tastemaker);
        TastemakerProfileEntity saved = jpa.findById(changed.getId()).orElse(changed);
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(jpa.save(saved));
    }

    @Override
    public Optional<TastemakerProfile> findById(TastemakerId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public Optional<TastemakerProfile> findByAccount(AccountId accountId) {
        return jpa.findByAccountId(accountId.value()).map(mapper::toDomain);
    }

    @Override
    public PageResult<TastemakerProfile> findByStatus(TastemakerStatus status, PageQuery page) {
        return Pages.toResult(jpa.findByStatus(status, Pages.toPageable(page, LATEST_FIRST)), page, mapper::toDomain);
    }
}
