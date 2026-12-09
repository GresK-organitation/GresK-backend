package com.gresk.modules.tastemaker.infrastructure.persistence.adapter;

import com.gresk.modules.tastemaker.domain.model.RecommendationAttribution;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationAttributionRepository;
import com.gresk.modules.tastemaker.infrastructure.persistence.mapper.RecommendationMapper;
import com.gresk.modules.tastemaker.infrastructure.persistence.repository.RecommendationAttributionJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaRecommendationAttributionRepositoryAdapter implements RecommendationAttributionRepository {

    private final RecommendationAttributionJpaRepository repo;
    private final RecommendationMapper mapper;

    @Override
    @Transactional
    public RecommendationAttribution save(RecommendationAttribution attribution) {
        return mapper.toDomain(repo.save(mapper.toEntity(attribution)));
    }

    @Override
    public List<RecommendationAttribution> findByTastemakerId(TastemakerId tastemakerId) {
        return repo.findByTastemakerId(tastemakerId.value()).stream()
                .map(mapper::toDomain)
                .toList();
    }
}
