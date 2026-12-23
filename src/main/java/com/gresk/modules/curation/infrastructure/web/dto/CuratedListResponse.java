package com.gresk.modules.curation.infrastructure.web.dto;

import com.gresk.modules.curation.domain.model.ListVisibility;
import com.gresk.modules.curation.domain.model.ListedEntryType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CuratedListResponse(UUID listId, UUID ownerId, String title, String description, ListVisibility visibility, List<Item> items,
                                  Instant createdAt, Instant updatedAt) {

    @Schema(name = "CuratedListItemResponse")
    public record Item(UUID itemId, ListedEntryType entryType, UUID entryId, int position, Instant addedAt) {}
}
