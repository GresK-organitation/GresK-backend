package com.gresk.modules.passport.domain.port.out;

import com.gresk.modules.passport.domain.model.Stamp;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StampRepositoryPort {
    boolean existsByTicketId(UUID ticketId);
    void save(Stamp stamp);
    Optional<Stamp> findById(UUID stampId);
    List<Stamp> findActiveByUserId(UUID userId);
    long countActiveByUserId(UUID userId);
    long countActiveByUserIdAndCapacityAtMost(UUID userId, int capacityThreshold);
    long countDistinctActiveCitiesByUserId(UUID userId);
}
