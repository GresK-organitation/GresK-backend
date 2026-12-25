package com.gresk.modules.venue.infrastructure.persistence.repository;

import com.gresk.modules.venue.domain.model.valueobject.VerificationStatus;
import com.gresk.modules.venue.infrastructure.persistence.entity.VenueEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface VenueJpaRepository extends JpaRepository<VenueEntity, UUID> {

    Optional<VenueEntity> findByExternalPlaceId(String externalPlaceId);

    @Query("""
            SELECT v FROM VenueEntity v
            WHERE (:status IS NULL OR v.verificationStatus = :status)
              AND (LOWER(v.name) LIKE LOWER(CONCAT('%', :text, '%')) OR LOWER(v.addressCity) LIKE LOWER(CONCAT('%', :text, '%')))
            """)
    Page<VenueEntity> search(@Param("text") String text, @Param("status") VerificationStatus status, Pageable page);
}
