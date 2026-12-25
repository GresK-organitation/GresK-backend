package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.ListPendingDraftsUseCase;
import com.gresk.modules.email.domain.model.EmailDraftReply;
import com.gresk.modules.email.domain.port.out.EmailDraftReplyRepository;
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
class ListPendingDraftsService implements ListPendingDraftsUseCase {

    private final EmailDraftReplyRepository drafts;

    @Override
    public PageResult<EmailDraftReply> execute(UUID promoterId, PageQuery page) {
        return drafts.findPendingPage(PromoterId.of(promoterId), page);
    }
}
