package com.gresk.modules.curation.infrastructure.persistence.mapper;

import com.gresk.modules.curation.domain.model.CuratedList;
import com.gresk.modules.curation.domain.model.CuratedListId;
import com.gresk.modules.curation.domain.model.CuratedListItem;
import com.gresk.modules.curation.domain.model.CuratedListItemId;
import com.gresk.modules.curation.infrastructure.persistence.entity.CuratedListEntity;
import com.gresk.modules.curation.infrastructure.persistence.entity.CuratedListItemEntity;
import com.gresk.shared.domain.id.UserId;
import org.springframework.stereotype.Component;

import java.util.Comparator;

@Component
public class CuratedListEntityMapper {

    public CuratedList toDomain(CuratedListEntity entity) {
        return CuratedList.reconstitute(CuratedListId.of(entity.getId()), UserId.of(entity.getOwnerId()), entity.getCreatedAt(), entity.getTitle(),
                entity.getDescription(), entity.getVisibility(), entity.getItems().stream()
                        .sorted(Comparator.comparingInt(CuratedListItemEntity::getPosition)).map(this::toDomain).toList(), entity.getUpdatedAt());
    }

    public CuratedListEntity toEntity(CuratedList list) {
        CuratedListEntity entity = CuratedListEntity.builder().id(list.getId().value()).ownerId(list.getOwnerId().value()).title(list.getTitle())
                .description(list.getDescription()).visibility(list.getVisibility()).createdAt(list.getCreatedAt())
                .updatedAt(list.getUpdatedAt()).build();
        list.getItems().forEach(item -> entity.addItem(toEntity(item)));
        return entity;
    }

    private CuratedListItem toDomain(CuratedListItemEntity entity) {
        return new CuratedListItem(CuratedListItemId.of(entity.getId()), entity.getEntryType(), entity.getEntryId(), entity.getPosition(),
                entity.getAddedAt());
    }

    private CuratedListItemEntity toEntity(CuratedListItem item) {
        return CuratedListItemEntity.builder().id(item.id().value()).entryType(item.entryType()).entryId(item.entryId())
                .position(item.position()).addedAt(item.addedAt()).build();
    }
}
