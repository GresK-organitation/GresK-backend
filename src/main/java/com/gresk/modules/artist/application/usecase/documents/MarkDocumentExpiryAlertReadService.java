package com.gresk.modules.artist.application.usecase.documents;

import com.gresk.modules.artist.application.dto.documents.DocumentExpiryAlertDetails;
import com.gresk.modules.artist.application.port.in.documents.MarkDocumentExpiryAlertReadUseCase;
import com.gresk.modules.artist.domain.exception.documents.DocumentExpiryAlertNotFoundException;
import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlert;
import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlertId;
import com.gresk.modules.artist.domain.port.out.documents.DocumentExpiryAlertRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class MarkDocumentExpiryAlertReadService implements MarkDocumentExpiryAlertReadUseCase {

    private final DocumentExpiryAlertRepository alerts;
    private final AlertNames names;

    @Override
    public DocumentExpiryAlertDetails execute(UUID alertId, UUID promoterId) {
        DocumentExpiryAlertId id = DocumentExpiryAlertId.of(alertId);
        DocumentExpiryAlert alert = alerts.findByIdAndPromoterId(id, PromoterId.of(promoterId))
                .orElseThrow(() -> new DocumentExpiryAlertNotFoundException(id));
        alert.markRead();
        return names.of(alerts.save(alert));
    }
}
