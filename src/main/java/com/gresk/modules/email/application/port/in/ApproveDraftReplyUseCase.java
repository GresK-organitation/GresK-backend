package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.application.command.ApproveDraftReplyCommand;
import com.gresk.modules.email.domain.model.EmailDraftReply;

/** La promotora da el visto bueno a un borrador y se envía. Es la única forma de que salga algo que ha escrito la IA. */
public interface ApproveDraftReplyUseCase {

    /** Si Gmail no lo envía, el borrador vuelve a esperar su revisión. */
    EmailDraftReply execute(ApproveDraftReplyCommand command);
}
