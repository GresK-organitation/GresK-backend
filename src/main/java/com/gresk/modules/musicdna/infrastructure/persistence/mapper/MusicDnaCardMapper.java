package com.gresk.modules.musicdna.infrastructure.persistence.mapper;

import com.gresk.modules.musicdna.domain.model.MusicDnaCard;
import com.gresk.modules.musicdna.domain.model.MusicDnaCardId;
import com.gresk.modules.musicdna.infrastructure.persistence.entity.MusicDnaCardEntity;
import com.gresk.modules.user.domain.model.UserId;
import com.gresk.shared.domain.valueobject.AssetId;
import org.springframework.stereotype.Component;

@Component
public class MusicDnaCardMapper {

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

    public MusicDnaCard toDomain(MusicDnaCardEntity e) {
        return MusicDnaCard.reconstitute(
                MusicDnaCardId.of(e.getId()),
                UserId.of(e.getUserId()),
                e.getShareToken(),
                AssetId.of(e.getImageAssetId()),
                e.getSummaryPhrase(),
                e.getSourceDnaCalculatedAt(),
                e.getCreatedAt()
        );
    }
}
