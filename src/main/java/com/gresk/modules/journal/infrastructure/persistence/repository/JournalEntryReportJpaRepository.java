package com.gresk.modules.journal.infrastructure.persistence.repository;

import com.gresk.modules.journal.domain.model.JournalReportStatus;
import com.gresk.modules.journal.infrastructure.persistence.entity.JournalEntryReportEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JournalEntryReportJpaRepository extends JpaRepository<JournalEntryReportEntity, UUID> {
    boolean existsByEntryIdAndReporterId(UUID entryId, UUID reporterId);
    boolean existsByEntryIdAndStatus(UUID entryId, JournalReportStatus status);
    List<JournalEntryReportEntity> findByStatusOrderByCreatedAtAsc(JournalReportStatus status);
    List<JournalEntryReportEntity> findByEntryIdAndStatus(UUID entryId, JournalReportStatus status);
}
