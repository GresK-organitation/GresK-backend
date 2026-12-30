package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.domain.model.EmailDraftReply;

import java.util.UUID;

/** Cambia el texto de un borrador sin enviarlo. El que propuso la IA se conserva. */
public interface EditDraftUseCase {

    EmailDraftReply execute(UUID draftId, UUID promoterId, String newBody);
}
