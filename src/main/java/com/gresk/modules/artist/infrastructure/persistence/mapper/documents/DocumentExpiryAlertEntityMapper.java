package com.gresk.modules.artist.infrastructure.persistence.mapper.documents;

import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlert;
import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlertId;
import com.gresk.modules.artist.domain.model.roster.BandMemberId;
import com.gresk.modules.artist.infrastructure.persistence.entity.documents.DocumentExpiryAlertEntity;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import org.springframework.stereotype.Component;

@Component
public class DocumentExpiryAlertEntityMapper {

    public DocumentExpiryAlert toDomain(DocumentExpiryAlertEntity entity) {
        return DocumentExpiryAlert.reconstitute(DocumentExpiryAlertId.of(entity.getId()), PromoterId.of(entity.getPromoterId()),
                ArtistId.of(entity.getArtistId()), BandMemberId.of(entity.getBandMemberId()), entity.getDocumentType(),
                entity.getExpiryDate(), entity.getMessage(), entity.isRead(), entity.getCreatedAt());
    }

    public DocumentExpiryAlertEntity toEntity(DocumentExpiryAlert alert) {
        return DocumentExpiryAlertEntity.builder()
                .id(alert.getId().value())
                .promoterId(alert.getPromoterId().value())
                .artistId(alert.getArtistId().value())
                .bandMemberId(alert.getBandMemberId().value())
                .documentType(alert.getDocumentType())
                .expiryDate(alert.getExpiryDate())
                .message(alert.getMessage())
                .read(alert.isRead())
                .createdAt(alert.getCreatedAt())
                .build();
    }
}
