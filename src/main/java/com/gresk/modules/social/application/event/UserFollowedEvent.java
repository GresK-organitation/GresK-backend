package com.gresk.modules.social.application.event;

import org.springframework.context.ApplicationEvent;

import java.util.UUID;

/**
 * Publicado cuando un follow queda activo (directo en cuenta pública, o tras
 * aceptar una solicitud en cuenta privada). Deliberadamente sin listener
 * todavía — deja el gancho listo para notificaciones futuras, mismo criterio
 * que CityDemandThresholdReachedEvent en el módulo discovery.
 */
public class UserFollowedEvent extends ApplicationEvent {

    private final UUID followerId;
    private final UUID followeeId;

    public UserFollowedEvent(Object source, UUID followerId, UUID followeeId) {
        super(source);
        this.followerId = followerId;
        this.followeeId = followeeId;
    }

    public UUID getFollowerId() { return followerId; }
    public UUID getFolloweeId() { return followeeId; }
}
