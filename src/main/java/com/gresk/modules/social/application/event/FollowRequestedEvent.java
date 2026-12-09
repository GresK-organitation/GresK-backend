package com.gresk.modules.social.application.event;

import org.springframework.context.ApplicationEvent;

import java.util.UUID;

/**
 * Publicado cuando alguien solicita seguir una cuenta privada. Deliberadamente
 * sin listener todavía — ver {@link UserFollowedEvent}.
 */
public class FollowRequestedEvent extends ApplicationEvent {

    private final UUID requesterId;
    private final UUID targetId;

    public FollowRequestedEvent(Object source, UUID requesterId, UUID targetId) {
        super(source);
        this.requesterId = requesterId;
        this.targetId = targetId;
    }

    public UUID getRequesterId() { return requesterId; }
    public UUID getTargetId() { return targetId; }
}
