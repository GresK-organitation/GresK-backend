package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.contract.domain.exception.ContractEventNotOwnedException;
import com.gresk.modules.contract.domain.exception.ContractLinkNotOwnedException;
import com.gresk.modules.contract.domain.exception.ContractShowNotOwnedException;
import com.gresk.modules.contract.domain.model.valueobject.ContractLayout;
import com.gresk.modules.contract.domain.model.valueobject.ContractLinks;
import com.gresk.modules.contract.domain.port.out.LogoRepository;
import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.rider.api.RiderApi;
import com.gresk.modules.show.api.ShowApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Un contrato solo puede apuntar a lo que es de su propia promotora. */
@Component
@RequiredArgsConstructor
class ContractLinkGuard {

    private final ArtistApi artists;
    private final RiderApi riders;
    private final EventApi events;
    private final ShowApi shows;
    private final LogoRepository logos;

    /** Los mismos vínculos con ese evento y, si es la ficha de una producción, también con ella. */
    ContractLinks linkToEvent(ContractLinks links, UUID eventId, UUID promoterId) {
        if (!events.isOwnedBy(eventId, promoterId)) throw new ContractEventNotOwnedException(eventId);
        return shows.findByEvent(eventId, promoterId).map(show -> links.toShow(show.id(), eventId)).orElseGet(() -> links.toEvent(eventId));
    }

    ContractLinks linkToShow(ContractLinks links, UUID showId, UUID promoterId) {
        return shows.find(showId, promoterId).map(show -> links.toShow(show.id(), show.eventId()))
                .orElseThrow(() -> new ContractShowNotOwnedException(showId));
    }

    void requireOwnArtist(UUID artistId, UUID promoterId) {
        if (artistId != null && !artists.isOwnedBy(artistId, promoterId)) throw new ContractLinkNotOwnedException("artista");
    }

    void requireOwnRider(UUID riderId, UUID promoterId) {
        if (riderId != null && !riders.isOwnedBy(riderId, promoterId)) throw new ContractLinkNotOwnedException("rider");
    }

    void requireOwnLogo(ContractLayout layout, UUID promoterId) {
        if (layout == null || layout.logoId() == null) return;
        boolean own = logos.findById(layout.logoId()).filter(logo -> logo.promoterId().value().equals(promoterId)).isPresent();
        if (!own) throw new ContractLinkNotOwnedException("logo");
    }
}
