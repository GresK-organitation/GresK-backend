package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.domain.model.EmailDraftReply;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Los borradores que esperan a la promotora, el más reciente primero. */
public interface ListPendingDraftsUseCase {

    PageResult<EmailDraftReply> execute(UUID promoterId, PageQuery page);
}
