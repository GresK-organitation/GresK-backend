package com.gresk.modules.venue.infrastructure.persistence.adapter;

import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.modules.venue.domain.model.valueobject.VerificationStatus;
import com.gresk.modules.venue.domain.port.out.VenueRepository;
import com.gresk.modules.venue.infrastructure.persistence.entity.VenueEntity;
import com.gresk.modules.venue.infrastructure.persistence.mapper.VenueEntityMapper;
import com.gresk.modules.venue.infrastructure.persistence.repository.VenueJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.VenueId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VenuePersistenceAdapter implements VenueRepository {

    /** El id desempata: sin él, dos salas con el mismo nombre podrían repetirse o faltar entre páginas. */
    private static final Sort BY_NAME = Sort.by("name", "id");

    private final VenueJpaRepository jpa;
    private final VenueEntityMapper  mapper;

    @Override
    @Transactional
    public Venue save(Venue venue) {
        VenueEntity changed = mapper.toEntity(venue);
        VenueEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.updateSheet(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Venue> findById(VenueId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public boolean existsById(VenueId id) {
        return jpa.existsById(id.value());
    }

    @Override
    public Optional<Venue> findByExternalPlaceId(String externalPlaceId) {
        return jpa.findByExternalPlaceId(externalPlaceId).map(mapper::toDomain);
    }

    @Override
    public PageResult<Venue> search(String text, VerificationStatus status, PageQuery page) {
        return Pages.toResult(jpa.search(text.trim(), status, Pages.toPageable(page, BY_NAME)), page, mapper::toDomain);
    }
}
