package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.DiscardDraftUseCase;
import com.gresk.modules.email.domain.model.EmailDraftReply;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
class DiscardDraftService implements DiscardDraftUseCase {

    private final OwnedEmails owned;

    @Override
    public void execute(UUID draftId, UUID promoterId) {
        owned.changeDraft(draftId, promoterId, EmailDraftReply::discard);
    }
}
