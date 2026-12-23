package com.gresk.modules.artist.application.usecase.documents;

import com.gresk.modules.artist.application.port.in.documents.MarkDocumentExpiryAlertReadUseCase;
import com.gresk.modules.artist.domain.exception.documents.DocumentExpiryAlertNotFoundException;
import com.gresk.modules.artist.domain.exception.documents.DocumentExpiryAlertNotOwnedException;
import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlert;
import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlertId;
import com.gresk.modules.artist.domain.port.out.documents.DocumentExpiryAlertRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class MarkDocumentExpiryAlertReadService implements MarkDocumentExpiryAlertReadUseCase {

    private final DocumentExpiryAlertRepository alertRepository;

    @Override
    public DocumentExpiryAlert execute(String alertId, String promoterId) {
        DocumentExpiryAlert alert = alertRepository.findById(DocumentExpiryAlertId.of(alertId))
                .orElseThrow(() -> new DocumentExpiryAlertNotFoundException(alertId));
        if (!alert.getPromoterId().equals(PromoterId.of(promoterId))) {
            throw new DocumentExpiryAlertNotOwnedException();
        }
        alert.markRead();
        return alertRepository.save(alert);
    }
}
