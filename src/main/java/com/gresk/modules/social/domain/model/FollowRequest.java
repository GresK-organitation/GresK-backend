package com.gresk.modules.social.domain.model;

import com.gresk.modules.social.domain.exception.CannotFollowSelfException;
import com.gresk.modules.social.domain.exception.FollowRequestNotFoundException;
import com.gresk.shared.domain.id.UserId;
import lombok.Getter;

import java.time.Instant;
import java.util.Objects;

/**
 * Solicitud para seguir una cuenta privada. Hay como mucho una por pareja: si se vuelve a pedir después de una respuesta, se
 * reabre la misma.
 */
@Getter
public final class FollowRequest {

    private final FollowRequestId id;
    private final UserId requesterId;
    private final UserId targetId;
    private FollowRequestStatus status;
    private Instant requestedAt;
    /** {@code null} mientras está pendiente. */
    private Instant respondedAt;

    public FollowRequest(FollowRequestId id, UserId requesterId, UserId targetId, FollowRequestStatus status, Instant requestedAt,
                         Instant respondedAt) {
        this.id = Objects.requireNonNull(id);
        this.requesterId = Objects.requireNonNull(requesterId);
        this.targetId = Objects.requireNonNull(targetId);
        this.status = Objects.requireNonNull(status);
        this.requestedAt = Objects.requireNonNull(requestedAt);
        this.respondedAt = respondedAt;
        if (requesterId.equals(targetId)) throw new CannotFollowSelfException();
    }

    public static FollowRequest create(UserId requesterId, UserId targetId) {
        return new FollowRequest(FollowRequestId.generate(), requesterId, targetId, FollowRequestStatus.PENDING, Instant.now(), null);
    }

    /** @throws FollowRequestNotFoundException si ya no está pendiente */
    public void accept() {
        respond(FollowRequestStatus.ACCEPTED);
    }

    /** @throws FollowRequestNotFoundException si ya no está pendiente */
    public void reject() {
        respond(FollowRequestStatus.REJECTED);
    }

    /** Vuelve a pedirlo. No hace nada si sigue pendiente. */
    public void reopen() {
        if (isPending()) return;
        status = FollowRequestStatus.PENDING;
        requestedAt = Instant.now();
        respondedAt = null;
    }

    public boolean isPending() {
        return status == FollowRequestStatus.PENDING;
    }

    private void respond(FollowRequestStatus answer) {
        if (!isPending()) throw new FollowRequestNotFoundException();
        status = answer;
        respondedAt = Instant.now();
    }
}
