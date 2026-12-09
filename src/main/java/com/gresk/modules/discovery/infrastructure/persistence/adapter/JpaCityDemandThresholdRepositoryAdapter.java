package com.gresk.modules.discovery.infrastructure.persistence.adapter;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.model.CityDemandThreshold;
import com.gresk.modules.discovery.domain.model.valueobject.CitySlug;
import com.gresk.modules.discovery.domain.port.out.CityDemandThresholdRepository;
import com.gresk.modules.discovery.infrastructure.persistence.mapper.CityDemandThresholdMapper;
import com.gresk.modules.discovery.infrastructure.persistence.repository.CityDemandThresholdJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaCityDemandThresholdRepositoryAdapter implements CityDemandThresholdRepository {

    private final CityDemandThresholdJpaRepository repo;
    private final CityDemandThresholdMapper mapper;

    @Override
    public boolean exists(ArtistId artistId, CitySlug citySlug, int threshold) {
        return repo.existsByArtistIdAndCitySlugAndThreshold(artistId.value(), citySlug.value(), threshold);
    }

    @Override
    @Transactional
    public CityDemandThreshold save(CityDemandThreshold threshold) {
        return mapper.toDomain(repo.save(mapper.toEntity(threshold)));
    }

    @Override
    public List<CityDemandThreshold> findByArtist(ArtistId artistId) {
        return repo.findByArtistId(artistId.value()).stream().map(mapper::toDomain).toList();
    }
}
