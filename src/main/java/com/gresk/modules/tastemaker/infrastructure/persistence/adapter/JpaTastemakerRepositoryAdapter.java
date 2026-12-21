package com.gresk.modules.tastemaker.infrastructure.persistence.adapter;

import com.gresk.shared.infrastructure.persistence.Pages;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.model.TastemakerStatus;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerRepository;
import com.gresk.modules.tastemaker.infrastructure.persistence.mapper.TastemakerProfileMapper;
import com.gresk.modules.tastemaker.infrastructure.persistence.repository.TastemakerProfileJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaTastemakerRepositoryAdapter implements TastemakerRepository {

    private final TastemakerProfileJpaRepository repo;
    private final TastemakerProfileMapper mapper;

    @Override
    @Transactional
    public TastemakerProfile save(TastemakerProfile profile) {
        return mapper.toDomain(repo.save(mapper.toEntity(profile)));
    }

    @Override
    public Optional<TastemakerProfile> findById(TastemakerId id) {
        return repo.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public Optional<TastemakerProfile> findByAccountId(AccountId accountId) {
        return repo.findByAccountId(accountId.value()).map(mapper::toDomain);
    }

    @Override
    public boolean existsByAccountId(AccountId accountId) {
        return repo.existsByAccountId(accountId.value());
    }

    @Override
    public List<TastemakerProfile> findByStatus(TastemakerStatus status, PageQuery page) {
        return repo.findByStatus(status, Pages.toPageable(page)).stream()
                .map(mapper::toDomain)
                .toList();
    }
}
