package com.gresk.modules.discovery.infrastructure.persistence.adapter;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.model.DemandSignal;
import com.gresk.modules.discovery.domain.model.valueobject.CitySlug;
import com.gresk.modules.discovery.domain.model.valueobject.DemandSignalStatus;
import com.gresk.modules.discovery.domain.port.out.DemandSignalRepository;
import com.gresk.modules.discovery.infrastructure.persistence.entity.DemandSignalEntity;
import com.gresk.modules.discovery.infrastructure.persistence.mapper.DemandSignalMapper;
import com.gresk.modules.discovery.infrastructure.persistence.repository.DemandSignalJpaRepository;
import com.gresk.modules.discovery.infrastructure.persistence.repository.GeoCityJpaRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaDemandSignalRepositoryAdapter implements DemandSignalRepository {

    private static final String ACTIVE = DemandSignalStatus.ACTIVE.name();

    private final DemandSignalJpaRepository repo;
    private final DemandSignalMapper mapper;
    private final GeoCityJpaRepository geoCityJpaRepository;

    @Override
    @Transactional
    public DemandSignal save(DemandSignal signal) {
        DemandSignalEntity entity = mapper.toEntity(signal);
        geoCityJpaRepository.findBySlug(signal.getCity().slug().value())
                .ifPresent(geoCity -> entity.setGeoCityId(geoCity.getId()));
        return mapper.toDomain(repo.save(entity));
    }

    @Override
    public Optional<DemandSignal> findByArtistAndUser(ArtistId artistId, UserId userId) {
        return repo.findByArtistIdAndUserId(artistId.value(), userId.value()).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public void delete(DemandSignal signal) {
        repo.deleteById(signal.getId().value());
    }

    @Override
    public long countByArtist(ArtistId artistId) {
        return repo.countByArtistIdAndStatus(artistId.value(), ACTIVE);
    }

    @Override
    public long countByArtistAndPeriod(ArtistId artistId, Instant from, Instant to) {
        return repo.countByArtistIdAndStatusAndCreatedAtBetween(artistId.value(), ACTIVE, from, to);
    }

    @Override
    public long countActiveByArtist(ArtistId artistId) {
        return repo.countByArtistIdAndStatus(artistId.value(), ACTIVE);
    }

    @Override
    public long countActiveByArtistAndCity(ArtistId artistId, CitySlug citySlug) {
        return repo.countByArtistIdAndCitySlugAndStatus(artistId.value(), citySlug.value(), ACTIVE);
    }

    @Override
    public long countRaisedByUserSince(UserId userId, Instant since) {
        return repo.countByUserIdAndStatusAndUpdatedAtAfter(userId.value(), ACTIVE, since);
    }

    @Override
    public boolean existsActiveByArtistAndUser(ArtistId artistId, UserId userId) {
        return repo.existsByArtistIdAndUserIdAndStatus(artistId.value(), userId.value(), ACTIVE);
    }

    @Override
    public Optional<CitySlug> topCityByArtist(ArtistId artistId) {
        return repo.topCitySlugByArtist(artistId.value()).map(CitySlug::new);
    }
}
