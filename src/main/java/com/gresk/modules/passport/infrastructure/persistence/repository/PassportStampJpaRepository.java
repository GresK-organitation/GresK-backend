package com.gresk.modules.passport.infrastructure.persistence.repository;

import com.gresk.modules.passport.infrastructure.persistence.entity.PassportStampEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface PassportStampJpaRepository extends JpaRepository<PassportStampEntity, UUID> {

    boolean existsByTicketId(UUID ticketId);

    List<PassportStampEntity> findByUserIdAndStatusOrderByIssuedAtDesc(UUID userId, String status);

    long countByUserIdAndStatus(UUID userId, String status);

    long countByUserIdAndStatusAndVenueCapacitySnapshotLessThanEqual(UUID userId, String status, int capacityThreshold);

    @Query("select count(distinct s.venueCity) from PassportStampEntity s " +
            "where s.userId = :userId and s.status = :status and s.venueCity is not null")
    long countDistinctCitiesByUserIdAndStatus(@Param("userId") UUID userId, @Param("status") String status);
}
