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

    public DocumentExpiryAlert toDomain(DocumentExpiryAlertEntity e) {
        return DocumentExpiryAlert.reconstitute(
                DocumentExpiryAlertId.of(e.getId()),
                PromoterId.of(e.getPromoterId()),
                ArtistId.of(e.getArtistId()),
                BandMemberId.of(e.getBandMemberId()),
                e.getDocumentType(),
                e.getExpiryDate(),
                e.getMessage(),
                e.isRead(),
                e.getCreatedAt()
        );
    }

    public DocumentExpiryAlertEntity toEntity(DocumentExpiryAlert a) {
        return DocumentExpiryAlertEntity.builder()
                .id(a.getId().value())
                .promoterId(a.getPromoterId().value())
                .artistId(a.getArtistId().value())
                .bandMemberId(a.getBandMemberId().value())
                .documentType(a.getDocumentType())
                .expiryDate(a.getExpiryDate())
                .message(a.getMessage())
                .read(a.isRead())
                .createdAt(a.getCreatedAt())
                .build();
    }
}
