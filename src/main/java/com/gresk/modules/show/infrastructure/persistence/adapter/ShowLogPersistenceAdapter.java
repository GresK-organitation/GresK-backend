package com.gresk.modules.show.infrastructure.persistence.adapter;

import com.gresk.modules.show.domain.model.ShowId;
import com.gresk.modules.show.domain.model.ShowLogEntry;
import com.gresk.modules.show.domain.port.out.ShowLogRepository;
import com.gresk.modules.show.infrastructure.persistence.mapper.ShowLogEntryEntityMapper;
import com.gresk.modules.show.infrastructure.persistence.repository.ShowLogEntryJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShowLogPersistenceAdapter implements ShowLogRepository {

    private static final Sort OLDEST_FIRST = Sort.by("occurredAt", "id");

    private final ShowLogEntryJpaRepository jpa;
    private final ShowLogEntryEntityMapper mapper;

    @Override
    @Transactional
    public ShowLogEntry save(ShowLogEntry entry) {
        return mapper.toDomain(jpa.save(mapper.toEntity(entry)));
    }

    @Override
    public PageResult<ShowLogEntry> findByShow(ShowId showId, PageQuery page) {
        return Pages.toResult(jpa.findByShowId(showId.value(), Pages.toPageable(page, OLDEST_FIRST)), page, mapper::toDomain);
    }
}
