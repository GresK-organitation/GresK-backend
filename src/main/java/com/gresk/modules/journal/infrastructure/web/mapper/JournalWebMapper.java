package com.gresk.modules.journal.infrastructure.web.mapper;

import com.gresk.modules.journal.application.dto.AuthoredJournalEntry;
import com.gresk.modules.journal.application.dto.BulkCreateResult;
import com.gresk.modules.journal.application.dto.ReportedJournalEntry;
import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.model.JournalEntryContent;
import com.gresk.modules.journal.domain.model.JournalMedia;
import com.gresk.modules.journal.domain.model.JournalMediaType;
import com.gresk.modules.journal.infrastructure.web.dto.AuthoredJournalEntryResponse;
import com.gresk.modules.journal.infrastructure.web.dto.BulkCreateResultResponse;
import com.gresk.modules.journal.infrastructure.web.dto.JournalEntryResponse;
import com.gresk.modules.journal.infrastructure.web.dto.ReportedJournalEntryResponse;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import com.gresk.shared.domain.port.out.VideoUrlResolverPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JournalWebMapper {

    private final ImageUrlResolverPort images;
    private final VideoUrlResolverPort videos;

    public JournalEntryResponse toResponse(JournalEntry entry) {
        JournalEntryContent content = entry.getContent();
        return new JournalEntryResponse(entry.getId().value(), entry.getUserId().value(), content.artistName(),
                content.artistId() == null ? null : content.artistId().value(), content.date().value(), content.date().precision(),
                content.venueName(), content.city(), content.eventId() == null ? null : content.eventId().value(), content.notes(),
                content.criteria().stream().map(criterion -> new JournalEntryResponse.Criterion(criterion.label(), criterion.value())).toList(),
                entry.getMedia().stream().map(this::toResponse).toList(), content.genre(), content.visibility(), entry.getSource(),
                entry.getCreatedAt(), entry.getUpdatedAt());
    }

    public AuthoredJournalEntryResponse toResponse(AuthoredJournalEntry authored) {
        return new AuthoredJournalEntryResponse(toResponse(authored.entry()), authored.authorName());
    }

    public ReportedJournalEntryResponse toResponse(ReportedJournalEntry reported) {
        return new ReportedJournalEntryResponse(toResponse(reported.entry()), reported.authorName(), reported.report().reportCount(),
                reported.report().firstReportedAt());
    }

    public BulkCreateResultResponse toResponse(BulkCreateResult result) {
        return new BulkCreateResultResponse(result.created().stream().map(this::toResponse).toList(),
                result.failures().stream().map(failure -> new BulkCreateResultResponse.Failure(failure.index(), failure.reason())).toList());
    }

    private JournalEntryResponse.Media toResponse(JournalMedia item) {
        String url = item.mediaType() == JournalMediaType.PHOTO
                ? images.resolveOrDefault(item.assetId()) : videos.resolveOrNull(item.assetId());
        return new JournalEntryResponse.Media(item.id().value(), item.mediaType(), url, item.displayOrder(), item.durationSeconds());
    }
}
