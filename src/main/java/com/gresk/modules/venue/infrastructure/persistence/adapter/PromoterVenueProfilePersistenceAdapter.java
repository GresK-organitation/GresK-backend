package com.gresk.modules.venue.infrastructure.persistence.adapter;

import com.gresk.modules.venue.domain.model.PromoterVenueProfile;
import com.gresk.modules.venue.domain.port.out.PromoterVenueProfileRepository;
import com.gresk.modules.venue.infrastructure.persistence.entity.PromoterVenueProfileEntity;
import com.gresk.modules.venue.infrastructure.persistence.mapper.PromoterVenueProfileEntityMapper;
import com.gresk.modules.venue.infrastructure.persistence.repository.PromoterVenueProfileJpaRepository;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.VenueId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PromoterVenueProfilePersistenceAdapter implements PromoterVenueProfileRepository {

    private final PromoterVenueProfileJpaRepository jpa;
    private final PromoterVenueProfileEntityMapper  mapper;

    @Override
    @Transactional
    public PromoterVenueProfile save(PromoterVenueProfile profile) {
        PromoterVenueProfileEntity changed = mapper.toEntity(profile);
        PromoterVenueProfileEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.updateNotes(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<PromoterVenueProfile> findByPromoterAndVenue(PromoterId promoterId, VenueId venueId) {
        return jpa.findByPromoterIdAndVenueId(promoterId.value(), venueId.value()).map(mapper::toDomain);
    }
}
