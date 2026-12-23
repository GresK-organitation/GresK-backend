package com.gresk.modules.artist.application.usecase.documents;

import com.gresk.modules.artist.application.port.in.documents.ListDocumentExpiryAlertsUseCase;
import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlert;
import com.gresk.modules.artist.domain.port.out.documents.DocumentExpiryAlertRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListDocumentExpiryAlertsService implements ListDocumentExpiryAlertsUseCase {

    private final DocumentExpiryAlertRepository alertRepository;

    @Override
    public List<DocumentExpiryAlert> execute(String promoterId) {
        return alertRepository.findAllByPromoterId(PromoterId.of(promoterId));
    }
}
