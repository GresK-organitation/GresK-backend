package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.ListShowDocumentsUseCase;
import com.gresk.modules.email.domain.model.valueobject.ShowDocument;
import com.gresk.modules.email.domain.port.out.EmailAttachmentRepository;
import com.gresk.modules.show.api.ShowApi;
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
class ListShowDocumentsService implements ListShowDocumentsUseCase {

    private final EmailAttachmentRepository attachments;
    private final ShowApi shows;

    @Override
    public PageResult<ShowDocument> execute(UUID showId, UUID promoterId, PageQuery page) {
        shows.get(showId, promoterId);
        return attachments.findPageByShow(showId, PromoterId.of(promoterId), page);
    }
}
