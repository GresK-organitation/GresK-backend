package com.gresk.modules.venue.infrastructure.persistence.repository;

import com.gresk.modules.venue.infrastructure.persistence.entity.VenueEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VenueJpaRepository extends JpaRepository<VenueEntity, UUID> {

    Optional<VenueEntity> findByExternalPlaceId(String externalPlaceId);

    @Query("""
            SELECT v FROM VenueEntity v
            WHERE :query IS NULL OR :query = ''
               OR LOWER(v.name) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(v.addressCity) LIKE LOWER(CONCAT('%', :query, '%'))
            """)
    List<VenueEntity> search(@Param("query") String query);
}
