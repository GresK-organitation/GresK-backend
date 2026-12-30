package com.gresk.modules.tastemaker.infrastructure.persistence.adapter;

import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.RecommendationAttribution;
import com.gresk.modules.tastemaker.domain.model.RecommendationId;
import com.gresk.modules.tastemaker.domain.model.RecommendationStatus;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.model.TastemakerStatus;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationAttributionRepository;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationRepository;
import com.gresk.modules.tastemaker.infrastructure.persistence.entity.RecommendationEntity;
import com.gresk.modules.tastemaker.infrastructure.persistence.mapper.TastemakerEntityMapper;
import com.gresk.modules.tastemaker.infrastructure.persistence.repository.RecommendationAttributionJpaRepository;
import com.gresk.modules.tastemaker.infrastructure.persistence.repository.RecommendationJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecommendationPersistenceAdapter implements RecommendationRepository, RecommendationAttributionRepository {

    private static final Sort LATEST_FIRST = Sort.by("createdAt", "id").descending();
    private static final Sort LATEST_PUBLISHED_FIRST = Sort.by("publishedAt", "id").descending();

    private final RecommendationJpaRepository jpa;
    private final RecommendationAttributionJpaRepository attributions;
    private final TastemakerEntityMapper mapper;

    @Override
    @Transactional
    public Recommendation save(Recommendation recommendation) {
        RecommendationEntity changed = mapper.toEntity(recommendation);
        RecommendationEntity saved = jpa.findById(changed.getId()).orElse(changed);
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(jpa.save(saved));
    }

    @Override
    public Optional<Recommendation> findById(RecommendationId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public PageResult<Recommendation> findByTastemaker(TastemakerId tastemakerId, PageQuery page) {
        return Pages.toResult(jpa.findByTastemakerId(tastemakerId.value(), Pages.toPageable(page, LATEST_FIRST)), page, mapper::toDomain);
    }

    @Override
    public PageResult<Recommendation> findPublishedBy(Collection<TastemakerId> tastemakerIds, PageQuery page) {
        return Pages.toResult(jpa.findByTastemakers(tastemakerIds.stream().map(TastemakerId::value).toList(),
                RecommendationStatus.PUBLISHED, TastemakerStatus.VERIFIED, Pages.toPageable(page, LATEST_PUBLISHED_FIRST)), page, mapper::toDomain);
    }

    @Override
    @Transactional
    public void saveIfAbsent(RecommendationAttribution attribution) {
        attributions.insertIfMissing(attribution.id(), attribution.recommendationId().value(), attribution.tastemakerId().value(),
                attribution.ticketId(), attribution.userId(), attribution.eventId(), attribution.attributedAt());
    }
}
