package com.gresk.modules.email.infrastructure.persistence.repository;

import com.gresk.modules.email.infrastructure.persistence.entity.EmailRiderVersionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface EmailRiderVersionJpaRepository extends JpaRepository<EmailRiderVersionEntity, UUID> {

    Optional<EmailRiderVersionEntity> findFirstByEventIdOrderByVersionNumberDesc(UUID eventId);

    Optional<EmailRiderVersionEntity> findFirstByEventIdAndConfirmedAtIsNotNullOrderByVersionNumberDesc(UUID eventId);

    Page<EmailRiderVersionEntity> findByEventId(UUID eventId, Pageable page);
}
