package com.gresk.modules.email.domain.port.out;

import com.gresk.modules.email.domain.model.EmailRiderVersion;
import com.gresk.modules.email.domain.model.EmailRiderVersionId;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.Optional;
import java.util.UUID;

public interface EmailRiderVersionRepository {

    EmailRiderVersion save(EmailRiderVersion version);

    Optional<EmailRiderVersion> findById(EmailRiderVersionId id);

    /** La última, esté confirmada o no. */
    Optional<EmailRiderVersion> findLatest(UUID eventId);

    /** El rider del evento: la última que la promotora ha dado por buena. */
    Optional<EmailRiderVersion> findActive(UUID eventId);

    /** La más reciente primero. */
    PageResult<EmailRiderVersion> findPage(UUID eventId, PageQuery page);
}
