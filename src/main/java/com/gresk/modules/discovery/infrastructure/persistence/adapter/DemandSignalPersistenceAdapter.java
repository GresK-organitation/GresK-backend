package com.gresk.modules.discovery.infrastructure.persistence.adapter;

import com.gresk.modules.discovery.domain.model.demand.DemandSignal;
import com.gresk.modules.discovery.domain.model.demand.DemandSignalStatus;
import com.gresk.modules.discovery.domain.port.out.DemandSignalRepository;
import com.gresk.modules.discovery.infrastructure.persistence.entity.DemandSignalEntity;
import com.gresk.modules.discovery.infrastructure.persistence.mapper.DemandSignalEntityMapper;
import com.gresk.modules.discovery.infrastructure.persistence.repository.DemandSignalJpaRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.valueobject.CitySlug;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DemandSignalPersistenceAdapter implements DemandSignalRepository {

    private static final String ACTIVE = DemandSignalStatus.ACTIVE.name();

    private final DemandSignalJpaRepository jpa;
    private final DemandSignalEntityMapper mapper;

    @Override
    @Transactional
    public void save(DemandSignal signal) {
        DemandSignalEntity changed = mapper.toEntity(signal);
        jpa.findById(changed.getId()).ifPresentOrElse(saved -> saved.update(changed), () -> jpa.save(changed));
    }

    @Override
    public Optional<DemandSignal> find(ArtistId artistId, UserId userId) {
        return jpa.findByArtistIdAndUserId(artistId.value(), userId.value()).map(mapper::toDomain);
    }

    @Override
    public long countActive(ArtistId artistId) {
        return jpa.countByArtistIdAndStatus(artistId.value(), ACTIVE);
    }

    @Override
    public long countActiveInCity(ArtistId artistId, CitySlug city) {
        return jpa.countByArtistIdAndCitySlugAndStatus(artistId.value(), city.value(), ACTIVE);
    }

    @Override
    public long countActiveFirstRaisedBetween(ArtistId artistId, Instant from, Instant to) {
        return jpa.countByArtistIdAndStatusAndCreatedAtBetween(artistId.value(), ACTIVE, from, to);
    }

    @Override
    public long countRaisedByUserSince(UserId userId, Instant since) {
        return jpa.countByUserIdAndStatusAndUpdatedAtAfter(userId.value(), ACTIVE, since);
    }

    @Override
    public boolean existsActive(ArtistId artistId, UserId userId) {
        return jpa.existsByArtistIdAndUserIdAndStatus(artistId.value(), userId.value(), ACTIVE);
    }
}
