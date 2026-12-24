package com.gresk.modules.email.infrastructure.persistence.repository;

import com.gresk.modules.email.infrastructure.persistence.entity.EmailAttachmentEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmailAttachmentJpaRepository extends JpaRepository<EmailAttachmentEntity, UUID> {

    List<EmailAttachmentEntity> findByEmailIdOrderByCreatedAtAsc(UUID emailId);

    @Query("SELECT COUNT(a) > 0 FROM EmailAttachmentEntity a WHERE a.emailId = :emailId AND (a.partId = :partId OR a.sha256 = :sha256)")
    boolean exists(@Param("emailId") UUID emailId, @Param("partId") String partId, @Param("sha256") String sha256);

    @Query("""
            SELECT a.filename FROM EmailAttachmentEntity a JOIN EmailMessageEntity m ON m.id = a.emailId
            WHERE a.id = :id AND a.promoterId = :promoterId AND m.showId = :showId AND a.reviewStatus <> AttachmentReviewStatus.BLOCKED""")
    Optional<String> findNameInShow(@Param("id") UUID id, @Param("showId") UUID showId, @Param("promoterId") UUID promoterId);

    @Query(value = """
            SELECT a AS attachment, m.subject AS subject, COALESCE(m.fromName, m.fromAddress) AS sender
            FROM EmailAttachmentEntity a JOIN EmailMessageEntity m ON m.id = a.emailId
            WHERE m.showId = :showId AND m.promoterId = :promoterId
            ORDER BY a.createdAt DESC, a.id
            """, countQuery = """
            SELECT COUNT(a) FROM EmailAttachmentEntity a JOIN EmailMessageEntity m ON m.id = a.emailId
            WHERE m.showId = :showId AND m.promoterId = :promoterId
            """)
    Page<DocumentRow> findByShow(@Param("showId") UUID showId, @Param("promoterId") UUID promoterId, Pageable page);

    interface DocumentRow {
        EmailAttachmentEntity getAttachment();
        String getSubject();
        String getSender();
    }
}
