package com.gresk.modules.review.infrastructure.persistence.repository;

import com.gresk.modules.review.domain.model.ReviewStatus;
import com.gresk.modules.review.infrastructure.persistence.entity.ReviewEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface ReviewJpaRepository extends JpaRepository<ReviewEntity, UUID> {

    boolean existsByTicketId(UUID ticketId);

    List<ReviewEntity> findByTicketIdIn(Collection<UUID> ticketIds);

    Page<ReviewEntity> findByUserId(UUID userId, Pageable pageable);

    Page<ReviewEntity> findByEventIdAndStatus(UUID eventId, ReviewStatus status, Pageable pageable);

    Page<ReviewEntity> findByUserIdInAndStatus(Collection<UUID> userIds, ReviewStatus status, Pageable pageable);
}
