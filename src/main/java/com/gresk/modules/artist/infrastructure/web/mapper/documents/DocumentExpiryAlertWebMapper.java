package com.gresk.modules.artist.infrastructure.web.mapper.documents;

import com.gresk.modules.artist.application.dto.documents.DocumentExpiryAlertDetails;
import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlert;
import com.gresk.modules.artist.infrastructure.web.dto.documents.DocumentExpiryAlertResponse;
import org.springframework.stereotype.Component;

@Component
public class DocumentExpiryAlertWebMapper {

    public DocumentExpiryAlertResponse toResponse(DocumentExpiryAlertDetails details) {
        DocumentExpiryAlert alert = details.alert();
        return new DocumentExpiryAlertResponse(alert.getId().value(), alert.getPromoterId().value(), alert.getArtistId().value(),
                details.artistName(), alert.getBandMemberId().value(), details.bandMemberName(), alert.getDocumentType(),
                alert.getExpiryDate(), alert.getMessage(), alert.isRead(), alert.getCreatedAt());
    }
}
