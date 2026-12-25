package com.gresk.modules.venue.infrastructure.persistence.repository;

import com.gresk.modules.venue.infrastructure.persistence.entity.PromoterVenueProfileEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PromoterVenueProfileJpaRepository extends JpaRepository<PromoterVenueProfileEntity, UUID> {
    Optional<PromoterVenueProfileEntity> findByPromoterIdAndVenueId(UUID promoterId, UUID venueId);
}
