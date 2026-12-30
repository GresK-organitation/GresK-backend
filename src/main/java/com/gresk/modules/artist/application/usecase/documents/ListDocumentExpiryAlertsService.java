package com.gresk.modules.artist.application.usecase.documents;

import com.gresk.modules.artist.application.dto.documents.DocumentExpiryAlertDetails;
import com.gresk.modules.artist.application.port.in.documents.ListDocumentExpiryAlertsUseCase;
import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlert;
import com.gresk.modules.artist.domain.port.out.documents.DocumentExpiryAlertRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListDocumentExpiryAlertsService implements ListDocumentExpiryAlertsUseCase {

    private final DocumentExpiryAlertRepository alerts;
    private final AlertNames names;

    @Override
    public PageResult<DocumentExpiryAlertDetails> execute(UUID promoterId, PageQuery page) {
        PageResult<DocumentExpiryAlert> found = alerts.findByPromoterId(PromoterId.of(promoterId), page);
        return new PageResult<>(names.of(found.content()), page, found.total());
    }
}
