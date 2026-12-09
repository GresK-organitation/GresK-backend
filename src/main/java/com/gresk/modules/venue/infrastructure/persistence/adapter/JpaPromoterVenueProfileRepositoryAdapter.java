package com.gresk.modules.venue.infrastructure.persistence.adapter;

import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.modules.venue.domain.model.PromoterVenueProfile;
import com.gresk.modules.venue.domain.model.VenueId;
import com.gresk.modules.venue.domain.port.out.PromoterVenueProfileRepositoryPort;
import com.gresk.modules.venue.infrastructure.persistence.mapper.PromoterVenueProfileMapper;
import com.gresk.modules.venue.infrastructure.persistence.repository.PromoterVenueProfileJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaPromoterVenueProfileRepositoryAdapter implements PromoterVenueProfileRepositoryPort {

    private final PromoterVenueProfileJpaRepository repo;
    private final PromoterVenueProfileMapper        mapper;

    @Override
    @Transactional
    public PromoterVenueProfile save(PromoterVenueProfile profile) {
        return mapper.toDomain(repo.save(mapper.toEntity(profile)));
    }

    @Override
    public Optional<PromoterVenueProfile> findByPromoterAndVenue(PromoterId promoterId, VenueId venueId) {
        return repo.findByPromoterIdAndVenueId(promoterId.value(), venueId.value()).map(mapper::toDomain);
    }
}
