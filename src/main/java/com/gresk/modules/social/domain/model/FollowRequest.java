package com.gresk.modules.social.domain.model;

import com.gresk.modules.social.domain.model.valueobject.FollowRequestStatus;
import com.gresk.modules.user.domain.model.UserId;

import java.time.Instant;
import java.util.Objects;

/**
 * Solicitud de follow hacia una cuenta privada. La fila se conserva y se
 * reactiva (nunca se duplica) cuando el mismo par (requester, target) vuelve
 * a intentar seguir tras un rechazo o un unfollow posterior a la aceptación
 * — mismo idioma que {@code DemandSignal} en el módulo discovery.
 */
public final class FollowRequest {

    private final FollowRequestId id;
    private final UserId requesterId;
    private final UserId targetId;
    private final Instant createdAt;

    private FollowRequestStatus status;
    private Instant respondedAt;

    private FollowRequest(FollowRequestId id, UserId requesterId, UserId targetId, FollowRequestStatus status,
                           Instant createdAt, Instant respondedAt) {
        this.id = Objects.requireNonNull(id, "FollowRequestId is required");
        this.requesterId = Objects.requireNonNull(requesterId, "requesterId is required");
        this.targetId = Objects.requireNonNull(targetId, "targetId is required");
        this.status = Objects.requireNonNull(status, "status is required");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt is required");
        this.respondedAt = respondedAt;
    }

    public static FollowRequest create(UserId requesterId, UserId targetId) {
        return new FollowRequest(FollowRequestId.generate(), requesterId, targetId,
                FollowRequestStatus.PENDING, Instant.now(), null);
    }

    public static FollowRequest reconstitute(FollowRequestId id, UserId requesterId, UserId targetId,
                                              FollowRequestStatus status, Instant createdAt, Instant respondedAt) {
        return new FollowRequest(id, requesterId, targetId, status, createdAt, respondedAt);
    }

    public void accept() {
        requirePending();
        this.status = FollowRequestStatus.ACCEPTED;
        this.respondedAt = Instant.now();
    }

    public void reject() {
        requirePending();
        this.status = FollowRequestStatus.REJECTED;
        this.respondedAt = Instant.now();
    }

    public void reactivate() {
        if (status == FollowRequestStatus.PENDING) {
            throw new IllegalStateException("FollowRequest is already pending: " + id);
        }
        this.status = FollowRequestStatus.PENDING;
        this.respondedAt = null;
    }

    private void requirePending() {
        if (status != FollowRequestStatus.PENDING) {
            throw new IllegalStateException("FollowRequest is not pending: " + id);
        }
    }

    public boolean isPending() { return status == FollowRequestStatus.PENDING; }

    public FollowRequestId getId() { return id; }
    public UserId getRequesterId() { return requesterId; }
    public UserId getTargetId() { return targetId; }
    public FollowRequestStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getRespondedAt() { return respondedAt; }
}
