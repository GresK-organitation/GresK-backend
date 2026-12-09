package com.gresk.modules.email.infrastructure.persistence.repository;

import com.gresk.modules.email.infrastructure.persistence.entity.EmailAttachmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface EmailAttachmentJpaRepository extends JpaRepository<EmailAttachmentEntity, UUID> {

    List<EmailAttachmentEntity> findByEmailIdOrderByCreatedAtAsc(UUID emailId);

    boolean existsByEmailIdAndPartId(UUID emailId, String partId);

    boolean existsByEmailIdAndSha256(UUID emailId, String sha256);

    @Query("""
            select a from EmailAttachmentEntity a, EmailMessageEntity m
             where a.emailId = m.id and m.showId = :showId and m.promoterId = :promoterId
             order by a.createdAt desc
            """)
    List<EmailAttachmentEntity> findByShow(@Param("showId") UUID showId, @Param("promoterId") UUID promoterId);
}
