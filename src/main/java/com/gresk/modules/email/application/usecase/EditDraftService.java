package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.EditDraftUseCase;
import com.gresk.modules.email.domain.model.EmailDraftReply;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
class EditDraftService implements EditDraftUseCase {

    private final OwnedEmails owned;

    @Override
    public EmailDraftReply execute(UUID draftId, UUID promoterId, String newBody) {
        return owned.changeDraft(draftId, promoterId, draft -> draft.edit(newBody));
    }
}
