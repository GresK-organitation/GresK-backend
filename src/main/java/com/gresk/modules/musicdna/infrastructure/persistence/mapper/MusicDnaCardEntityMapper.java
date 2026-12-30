package com.gresk.modules.musicdna.infrastructure.persistence.mapper;

import com.gresk.modules.musicdna.domain.model.MusicDnaCard;
import com.gresk.modules.musicdna.domain.model.MusicDnaCardId;
import com.gresk.modules.musicdna.infrastructure.persistence.entity.MusicDnaCardEntity;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.valueobject.AssetId;
import org.springframework.stereotype.Component;

@Component
public class MusicDnaCardEntityMapper {

    public MusicDnaCardEntity toEntity(MusicDnaCard card) {
        return MusicDnaCardEntity.builder()
                .id(card.id().value())
                .userId(card.userId().value())
                .shareToken(card.shareToken())
                .imageAssetId(card.imageAssetId().value())
                .summaryPhrase(card.summaryPhrase())
                .sourceDnaCalculatedAt(card.sourceDnaCalculatedAt())
                .createdAt(card.createdAt())
                .build();
    }

    public MusicDnaCard toDomain(MusicDnaCardEntity entity) {
        return new MusicDnaCard(new MusicDnaCardId(entity.getId()), UserId.of(entity.getUserId()), entity.getShareToken(),
                AssetId.of(entity.getImageAssetId()), entity.getSummaryPhrase(), entity.getSourceDnaCalculatedAt(), entity.getCreatedAt());
    }
}
