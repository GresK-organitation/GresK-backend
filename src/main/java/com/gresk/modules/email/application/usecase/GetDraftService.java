package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.dto.DraftDetail;
import com.gresk.modules.email.application.port.in.GetDraftUseCase;
import com.gresk.modules.email.domain.model.EmailDraftReply;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class GetDraftService implements GetDraftUseCase {

    private final OwnedEmails owned;

    @Override
    public DraftDetail execute(UUID draftId, UUID promoterId) {
        EmailDraftReply draft = owned.draft(draftId, promoterId);
        return new DraftDetail(draft, owned.email(draft.getEmailId().value(), promoterId));
    }
}
