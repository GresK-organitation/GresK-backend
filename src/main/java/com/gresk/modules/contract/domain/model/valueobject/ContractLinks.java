package com.gresk.modules.contract.domain.model.valueobject;

import com.gresk.shared.domain.LinkStatus;

import java.util.UUID;

/**
 * Con qué está relacionado un contrato. Lo que no tiene es {@code null}.
 *
 * @param status si pertenece a una producción o evento, si es general o si está pendiente de asignar
 */
public record ContractLinks(UUID showId, UUID eventId, LinkStatus status, UUID artistId, UUID riderId) {

    public ContractLinks {
        if (status == null) status = LinkStatus.UNASSIGNED;
    }

    public static ContractLinks none() {
        return new ContractLinks(null, null, LinkStatus.UNASSIGNED, null, null);
    }

    /** @param eventId la ficha de venta de esa producción, o {@code null} si aún no tiene */
    public ContractLinks toShow(UUID showId, UUID eventId) {
        return new ContractLinks(showId, eventId, LinkStatus.LINKED, artistId, riderId);
    }

    /** Un evento que no es de ninguna producción. */
    public ContractLinks toEvent(UUID eventId) {
        return new ContractLinks(null, eventId, LinkStatus.LINKED, artistId, riderId);
    }

    /** No es de ninguna producción, y ya no hay que asignarlo. */
    public ContractLinks general() {
        return new ContractLinks(null, null, LinkStatus.GENERAL, artistId, riderId);
    }

    /** Vuelve a estar pendiente de asignar. */
    public ContractLinks unassigned() {
        return new ContractLinks(null, null, LinkStatus.UNASSIGNED, artistId, riderId);
    }

    public ContractLinks with(UUID artistId, UUID riderId) {
        return new ContractLinks(showId, eventId, status, artistId, riderId);
    }
}
