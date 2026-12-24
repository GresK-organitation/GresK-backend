package com.gresk.modules.email.domain.model.valueobject;

import com.gresk.shared.domain.LinkStatus;

import java.util.UUID;

/** A qué producción o ficha pública pertenece un correo. {@code general} es "a ninguna", y no lo mismo que estar sin asignar. */
public record EmailLink(LinkStatus status, UUID showId, UUID eventId) {

    public static EmailLink unassigned() {
        return new EmailLink(LinkStatus.UNASSIGNED, null, null);
    }

    public static EmailLink general() {
        return new EmailLink(LinkStatus.GENERAL, null, null);
    }

    /** @param eventId ficha pública de la producción; null si todavía no tiene */
    public static EmailLink toShow(UUID showId, UUID eventId) {
        return new EmailLink(LinkStatus.LINKED, showId, eventId);
    }

    /** Ficha pública que no cuelga de ninguna producción. */
    public static EmailLink toEvent(UUID eventId) {
        return new EmailLink(LinkStatus.LINKED, null, eventId);
    }

    public boolean isUnassigned() {
        return status == LinkStatus.UNASSIGNED;
    }

    public boolean isLinked() {
        return showId != null || eventId != null;
    }
}
