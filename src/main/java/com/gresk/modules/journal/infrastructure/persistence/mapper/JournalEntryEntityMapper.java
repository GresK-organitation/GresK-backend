package com.gresk.modules.journal.infrastructure.persistence.mapper;

import com.gresk.modules.journal.domain.model.ApproxDate;
import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.model.JournalEntryContent;
import com.gresk.modules.journal.domain.model.JournalMedia;
import com.gresk.modules.journal.domain.model.JournalMediaId;
import com.gresk.modules.journal.infrastructure.persistence.entity.JournalEntryEntity;
import com.gresk.modules.journal.infrastructure.persistence.entity.JournalEntryMediaEntity;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.JournalEntryId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.valueobject.AssetId;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class JournalEntryEntityMapper {

    public JournalEntry toDomain(JournalEntryEntity entity) {
        JournalEntryContent content = new JournalEntryContent(entity.getArtistName(),
                entity.getArtistId() == null ? null : ArtistId.of(entity.getArtistId()),
                new ApproxDate(entity.getApproxDate(), entity.getDatePrecision()), entity.getVenueName(), entity.getCity(),
                entity.getEventId() == null ? null : new EventId(entity.getEventId()), entity.getNotes(), entity.getCriteria(),
                entity.getGenre(), entity.getVisibility());
        return new JournalEntry(JournalEntryId.of(entity.getId()), UserId.of(entity.getUserId()), entity.getSource(), content,
                entity.getMedia().stream().map(JournalEntryEntityMapper::toDomain).toList(), entity.getCreatedAt(), entity.getUpdatedAt());
    }

    public JournalEntryEntity toEntity(JournalEntry entry) {
        JournalEntryContent content = entry.getContent();
        JournalEntryEntity entity = JournalEntryEntity.builder()
                .id(entry.getId().value())
                .userId(entry.getUserId().value())
                .artistName(content.artistName())
                .artistId(content.artistId() == null ? null : content.artistId().value())
                .approxDate(content.date().value())
                .datePrecision(content.date().precision())
                .venueName(content.venueName())
                .city(content.city())
                .eventId(content.eventId() == null ? null : content.eventId().value())
                .notes(content.notes())
                .criteria(content.criteria())
                .genre(content.genre())
                .visibility(content.visibility())
                .source(entry.getSource())
                .createdAt(entry.getCreatedAt())
                .updatedAt(entry.getUpdatedAt())
                .build();
        entry.getMedia().forEach(item -> entity.addMedia(toEntity(item)));
        return entity;
    }

    private static JournalMedia toDomain(JournalEntryMediaEntity item) {
        return new JournalMedia(new JournalMediaId(item.getId()), item.getMediaType(), AssetId.of(item.getAssetId()), item.getDisplayOrder(),
                item.getDurationSeconds());
    }

    private static JournalEntryMediaEntity toEntity(JournalMedia item) {
        return JournalEntryMediaEntity.builder()
                .id(item.id().value())
                .mediaType(item.mediaType())
                .assetId(item.assetId().value())
                .displayOrder(item.displayOrder())
                .durationSeconds(item.durationSeconds())
                .createdAt(Instant.now())
                .build();
    }
}
