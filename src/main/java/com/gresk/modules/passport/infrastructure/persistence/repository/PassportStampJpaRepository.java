package com.gresk.modules.passport.infrastructure.persistence.repository;

import com.gresk.modules.passport.domain.model.StampStatus;
import com.gresk.modules.passport.infrastructure.persistence.entity.PassportStampEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface PassportStampJpaRepository extends JpaRepository<PassportStampEntity, UUID> {

    List<PassportStampEntity> findByUserIdAndStatusOrderByIssuedAtDescIdDesc(UUID userId, StampStatus status);

    long countByUserIdAndStatus(UUID userId, StampStatus status);

    long countByUserIdAndStatusAndVenueCapacityLessThanEqual(UUID userId, StampStatus status, int capacity);

    @Query("SELECT count(DISTINCT s.venueCity) FROM PassportStampEntity s WHERE s.userId = :user AND s.status = :status")
    long countCities(@Param("user") UUID userId, @Param("status") StampStatus status);
}
