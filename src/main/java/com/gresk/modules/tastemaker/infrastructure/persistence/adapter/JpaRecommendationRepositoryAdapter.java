package com.gresk.modules.tastemaker.infrastructure.persistence.adapter;

import com.gresk.shared.infrastructure.persistence.Pages;
import com.gresk.shared.domain.PageQuery;
import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.RecommendationId;
import com.gresk.modules.tastemaker.domain.model.RecommendationStatus;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationRepository;
import com.gresk.modules.tastemaker.infrastructure.persistence.mapper.RecommendationMapper;
import com.gresk.modules.tastemaker.infrastructure.persistence.repository.RecommendationJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaRecommendationRepositoryAdapter implements RecommendationRepository {

    private final RecommendationJpaRepository repo;
    private final RecommendationMapper mapper;

    @Override
    @Transactional
    public Recommendation save(Recommendation recommendation) {
        return mapper.toDomain(repo.save(mapper.toEntity(recommendation)));
    }

    @Override
    public Optional<Recommendation> findById(RecommendationId id) {
        return repo.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public List<Recommendation> findByTastemakerId(TastemakerId tastemakerId, PageQuery page) {
        return repo.findByTastemakerId(tastemakerId.value(), Pages.toPageable(page)).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Recommendation> findPublishedByTastemakerIds(List<TastemakerId> tastemakerIds, PageQuery page) {
        List<java.util.UUID> ids = tastemakerIds.stream().map(TastemakerId::value).toList();
        return repo.findByTastemakerIdInAndStatusOrderByPublishedAtDesc(ids, RecommendationStatus.PUBLISHED, Pages.toPageable(page))
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}
