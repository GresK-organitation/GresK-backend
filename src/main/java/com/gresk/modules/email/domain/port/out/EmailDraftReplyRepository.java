package com.gresk.modules.email.domain.port.out;

import com.gresk.modules.email.domain.model.EmailDraftReply;
import com.gresk.modules.email.domain.model.EmailDraftReplyId;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmailDraftReplyRepository {

    EmailDraftReply save(EmailDraftReply draft);

    Optional<EmailDraftReply> findById(EmailDraftReplyId id);

    /** Bloquea el borrador hasta el final de la transacción. */
    Optional<EmailDraftReply> findByIdForUpdate(EmailDraftReplyId id);

    /** Los que esperan a la promotora, el más reciente primero. */
    PageResult<EmailDraftReply> findPendingPage(PromoterId promoterId, PageQuery page);

    int countPendingByEvent(UUID eventId, PromoterId promoterId);

    /** Aprobados antes de ese momento y que no consta que se enviaran: el proceso murió a medias. */
    List<EmailDraftReplyId> findApprovedBefore(Instant limit);
}
