package com.gresk.modules.trends.infrastructure.persistence.adapter;

import com.gresk.modules.trends.domain.exception.DuplicateFeedSourceException;
import com.gresk.modules.trends.domain.model.FeedSource;
import com.gresk.modules.trends.domain.model.FeedSourceId;
import com.gresk.modules.trends.domain.model.FeedSourceStatus;
import com.gresk.modules.trends.domain.port.out.FeedSourceRepository;
import com.gresk.modules.trends.infrastructure.persistence.entity.FeedSourceEntity;
import com.gresk.modules.trends.infrastructure.persistence.mapper.FeedSourceEntityMapper;
import com.gresk.modules.trends.infrastructure.persistence.repository.FeedSourceJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FeedSourcePersistenceAdapter implements FeedSourceRepository {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("requestedAt"), Sort.Order.asc("id"));

    private final FeedSourceJpaRepository jpa;
    private final FeedSourceEntityMapper mapper;

    @Override
    @Transactional
    public void save(FeedSource feedSource) {
        FeedSourceEntity changed = mapper.toEntity(feedSource);
        jpa.findById(changed.getId()).ifPresentOrElse(saved -> saved.update(changed), () -> insert(changed));
    }

    @Override
    public Optional<FeedSource> findById(FeedSourceId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public boolean existsByFeedUrl(String feedUrl) {
        return jpa.existsByFeedUrl(feedUrl);
    }

    @Override
    public PageResult<FeedSource> findPage(PageQuery page) {
        return Pages.toResult(jpa.findAll(Pages.toPageable(page, NEWEST_FIRST)), page, mapper::toDomain);
    }

    @Override
    public List<FeedSource> findApproved() {
        return jpa.findByStatusOrderById(FeedSourceStatus.APPROVED).stream().map(mapper::toDomain).toList();
    }

    /** Dos altas a la vez del mismo feed pasan las dos la comprobación previa: aquí decide la clave única. */
    private void insert(FeedSourceEntity source) {
        try {
            jpa.saveAndFlush(source);
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateFeedSourceException(source.getFeedUrl());
        }
    }
}
