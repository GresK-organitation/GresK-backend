package com.gresk.modules.trends.infrastructure.persistence.adapter;

import com.gresk.modules.trends.domain.model.Chronicle;
import com.gresk.modules.trends.domain.model.ChronicleId;
import com.gresk.modules.trends.domain.model.ChronicleStatus;
import com.gresk.modules.trends.domain.model.FeedSourceId;
import com.gresk.modules.trends.domain.port.out.ChronicleRepository;
import com.gresk.modules.trends.infrastructure.persistence.mapper.ChronicleEntityMapper;
import com.gresk.modules.trends.infrastructure.persistence.repository.ChronicleJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChroniclePersistenceAdapter implements ChronicleRepository {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("originalPublishedAt"), Sort.Order.desc("id"));

    private final ChronicleJpaRepository jpa;
    private final ChronicleEntityMapper mapper;

    @Override
    @Transactional
    public void saveAll(List<Chronicle> chronicles) {
        chronicles.forEach(this::save);
    }

    @Override
    @Transactional
    public void save(Chronicle chronicle) {
        jpa.findById(chronicle.getId().value()).ifPresentOrElse(saved -> saved.changeStatus(chronicle.getStatus()),
                () -> jpa.save(mapper.toEntity(chronicle)));
    }

    @Override
    public Optional<Chronicle> findById(ChronicleId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public PageResult<Chronicle> findPublished(PageQuery page) {
        return Pages.toResult(jpa.findByStatus(ChronicleStatus.PUBLISHED, Pages.toPageable(page, NEWEST_FIRST)), page, mapper::toDomain);
    }

    @Override
    public Set<String> findKnownGuids(FeedSourceId feedSourceId, Collection<String> guids) {
        return guids.isEmpty() ? Set.of() : jpa.findKnownGuids(feedSourceId.value(), guids);
    }

    @Override
    public Set<String> findKnownLinks(Collection<String> links) {
        return links.isEmpty() ? Set.of() : jpa.findKnownLinks(links);
    }
}
