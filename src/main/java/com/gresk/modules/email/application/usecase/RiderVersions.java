package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.exception.RiderVersionNotFoundException;
import com.gresk.modules.email.domain.model.EmailRiderVersion;
import com.gresk.modules.email.domain.model.EmailRiderVersionId;
import com.gresk.modules.email.domain.port.out.EmailRiderVersionRepository;
import com.gresk.modules.event.api.EventApi;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.port.out.UserTurnPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.function.UnaryOperator;

/** Las versiones del rider de los eventos de una promotora. */
@Component
@RequiredArgsConstructor
class RiderVersions {

    /** El número de versión sale de la anterior: dos a la vez tienen que ir en fila. */
    static final String TURN = "email-rider";

    private final EmailRiderVersionRepository riders;
    private final EventApi events;
    private final UserTurnPort turns;

    void requireOwnEvent(UUID eventId, UUID promoterId) {
        events.getOwned(eventId, promoterId);
    }

    /** 404 también si la versión es de otro evento. */
    EmailRiderVersion find(UUID eventId, UUID versionId, UUID promoterId) {
        requireOwnEvent(eventId, promoterId);
        EmailRiderVersionId id = new EmailRiderVersionId(versionId);
        return riders.findById(id).filter(version -> version.getEventId().equals(eventId)).orElseThrow(() -> new RiderVersionNotFoundException(id));
    }

    /** Necesita una transacción. {@code next} recibe la versión anterior, o null si no hay ninguna. */
    EmailRiderVersion append(UUID eventId, PromoterId promoterId, UnaryOperator<EmailRiderVersion> next) {
        turns.take(TURN, UserId.of(promoterId.value()));
        return riders.save(next.apply(riders.findLatest(eventId).orElse(null)));
    }
}
