package com.gresk.modules.show.infrastructure.web.dto;

import com.gresk.modules.show.domain.model.ShowLogEntry;
import com.gresk.modules.show.domain.model.valueobject.LogEntryType;
import com.gresk.shared.domain.valueobject.AssetId;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ShowLogEntryResponse(UUID id, UUID showId, LogEntryType type, String actor, Instant occurredAt, String description,
                                   String relatedParty, List<String> attachments) {

    public static ShowLogEntryResponse from(ShowLogEntry entry) {
        return new ShowLogEntryResponse(entry.id(), entry.showId().value(), entry.type(), entry.actor(), entry.occurredAt(),
                entry.description(), entry.relatedParty(), entry.attachments().stream().map(AssetId::value).toList());
    }
}
