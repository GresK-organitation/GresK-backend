package com.gresk.modules.passport.infrastructure.persistence.adapter;

import com.gresk.modules.passport.domain.model.Stamp;
import com.gresk.modules.passport.domain.model.valueobject.StampStatus;
import com.gresk.modules.passport.domain.port.out.StampRepositoryPort;
import com.gresk.modules.passport.infrastructure.persistence.mapper.StampMapper;
import com.gresk.modules.passport.infrastructure.persistence.repository.PassportStampJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaStampRepositoryAdapter implements StampRepositoryPort {

    private final PassportStampJpaRepository repo;
    private final StampMapper mapper;

    @Override
    public boolean existsByTicketId(UUID ticketId) {
        return repo.existsByTicketId(ticketId);
    }

    @Override
    @Transactional
    public void save(Stamp stamp) {
        repo.save(mapper.toEntity(stamp));
    }

    @Override
    public Optional<Stamp> findById(UUID stampId) {
        return repo.findById(stampId).map(mapper::toDomain);
    }

    @Override
    public List<Stamp> findActiveByUserId(UUID userId) {
        return repo.findByUserIdAndStatusOrderByIssuedAtDesc(userId, StampStatus.ACTIVE.name())
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public long countActiveByUserId(UUID userId) {
        return repo.countByUserIdAndStatus(userId, StampStatus.ACTIVE.name());
    }

    @Override
    public long countActiveByUserIdAndCapacityAtMost(UUID userId, int capacityThreshold) {
        return repo.countByUserIdAndStatusAndVenueCapacitySnapshotLessThanEqual(userId, StampStatus.ACTIVE.name(), capacityThreshold);
    }

    @Override
    public long countDistinctActiveCitiesByUserId(UUID userId) {
        return repo.countDistinctCitiesByUserIdAndStatus(userId, StampStatus.ACTIVE.name());
    }
}
