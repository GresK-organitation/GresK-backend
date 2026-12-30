package com.gresk.modules.email.domain.port.out;

import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.EmailMessageId;
import com.gresk.modules.email.domain.model.valueobject.EmailLink;
import com.gresk.modules.email.domain.model.valueobject.EventEmailStats;
import com.gresk.shared.domain.LinkStatus;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface EmailMessageRepository {

    EmailMessage save(EmailMessage email);

    Optional<EmailMessage> findById(EmailMessageId id);

    /** Bloquea el correo hasta el final de la transacción. */
    Optional<EmailMessage> findByIdForUpdate(EmailMessageId id);

    /** El identificador es de Gmail y solo es único dentro del buzón de cada promotora. */
    Optional<EmailMessage> findByExternalId(PromoterId promoterId, String externalMessageId);

    /** El más reciente primero. */
    PageResult<EmailMessage> findPage(PromoterId promoterId, PageQuery page);

    /** El más reciente primero. */
    PageResult<EmailMessage> findPageByEvent(UUID eventId, PromoterId promoterId, PageQuery page);

    /** Recibidos y enviados, el más antiguo primero. */
    PageResult<EmailMessage> findThreadPage(PromoterId promoterId, String threadId, PageQuery page);

    /** Los últimos mensajes de un hilo, el más antiguo primero. */
    List<EmailMessage> findLatestInThread(PromoterId promoterId, String threadId, int limit);

    /** El vínculo del mensaje más reciente del hilo entre los que están en uno de esos estados. */
    Optional<EmailLink> findThreadLink(PromoterId promoterId, String threadId, Set<LinkStatus> statuses);

    /**
     * Cambia el vínculo de los demás mensajes del hilo que estaban sin asignar o tenían el mismo que este. Los que la promotora asignó a otro
     * sitio no se tocan.
     */
    void relinkThread(EmailMessage source, EmailLink previous);

    EventEmailStats countByEvent(UUID eventId, PromoterId promoterId);

    /** Los que hay que volver a clasificar: les toca un reintento o se quedaron a medias antes de {@code stuckBefore}. */
    List<EmailMessageId> findToProcess(Instant now, Instant stuckBefore, int limit);
}
