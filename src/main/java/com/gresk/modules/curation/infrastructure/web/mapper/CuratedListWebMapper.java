package com.gresk.modules.curation.infrastructure.web.mapper;

import com.gresk.modules.curation.domain.model.CuratedList;
import com.gresk.modules.curation.domain.model.CuratedListItem;
import com.gresk.modules.curation.infrastructure.web.dto.CuratedListResponse;
import org.springframework.stereotype.Component;

@Component
public class CuratedListWebMapper {

    public CuratedListResponse toResponse(CuratedList list) {
        return new CuratedListResponse(list.getId().value(), list.getOwnerId().value(), list.getTitle(), list.getDescription(),
                list.getVisibility(), list.getItems().stream().map(this::toResponse).toList(), list.getCreatedAt(), list.getUpdatedAt());
    }

    private CuratedListResponse.Item toResponse(CuratedListItem item) {
        return new CuratedListResponse.Item(item.id().value(), item.entryType(), item.entryId(), item.position(), item.addedAt());
    }
}
