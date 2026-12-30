package com.gresk.modules.email.infrastructure.persistence.repository;

import com.gresk.modules.email.infrastructure.persistence.entity.EmailEntityRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface EmailEntityRecordJpaRepository extends JpaRepository<EmailEntityRecordEntity, UUID> {

    @Query("""
            SELECT r FROM EmailEntityRecordEntity r JOIN EmailMessageEntity m ON m.id = r.emailId
            WHERE m.eventId = :eventId AND m.promoterId = :promoterId
            ORDER BY m.receivedAt, r.createdAt
            """)
    List<EmailEntityRecordEntity> findByEvent(@Param("eventId") UUID eventId, @Param("promoterId") UUID promoterId);
}
