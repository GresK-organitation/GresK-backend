package com.gresk.modules.email.infrastructure.persistence.repository;

import com.gresk.modules.email.api.EmailSummaryView;
import com.gresk.modules.email.infrastructure.persistence.entity.EmailMessageEntity;
import com.gresk.shared.domain.LinkStatus;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface EmailDirectoryJpaRepository extends org.springframework.data.repository.Repository<EmailMessageEntity, UUID> {

    @Query("""
            SELECT new com.gresk.modules.email.api.EmailSummaryView(m.id, m.subject, m.fromName, m.fromAddress, CAST(m.classification AS string),
                                                                    CAST(m.processingStatus AS string), m.receivedAt)
            FROM EmailMessageEntity m
            WHERE m.promoterId = :promoterId AND (m.showId = :showId OR m.eventId = :eventId)
            ORDER BY m.receivedAt DESC, m.id DESC""")
    List<EmailSummaryView> findByShow(@Param("showId") UUID showId, @Param("eventId") UUID eventId, @Param("promoterId") UUID promoterId, Limit limit);

    @Query("""
            SELECT new com.gresk.modules.email.api.EmailSummaryView(m.id, m.subject, m.fromName, m.fromAddress, CAST(m.classification AS string),
                                                                    CAST(m.processingStatus AS string), m.receivedAt)
            FROM EmailMessageEntity m
            WHERE m.promoterId = :promoterId AND m.linkStatus = LinkStatus.UNASSIGNED
            ORDER BY m.receivedAt DESC, m.id DESC""")
    List<EmailSummaryView> findUnassigned(@Param("promoterId") UUID promoterId, Limit limit);

    int countByPromoterIdAndLinkStatus(UUID promoterId, LinkStatus status);

    @Query("""
            SELECT new com.gresk.modules.email.api.EmailSummaryView(m.id, m.subject, m.fromName, m.fromAddress, CAST(m.classification AS string),
                                                                    CAST(m.processingStatus AS string), m.receivedAt)
            FROM EmailMessageEntity m
            WHERE m.promoterId = :promoterId
              AND (m.subject ILIKE :pattern ESCAPE '!' OR m.fromName ILIKE :pattern ESCAPE '!' OR m.fromAddress ILIKE :pattern ESCAPE '!')
            ORDER BY m.receivedAt DESC, m.id DESC""")
    List<EmailSummaryView> search(@Param("promoterId") UUID promoterId, @Param("pattern") String pattern, Limit limit);
}
