package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.domain.exception.EventNotFoundException;
import com.gresk.modules.event.domain.exception.ForbiddenOperationException;
import com.gresk.modules.event.domain.exception.InvalidEventTransitionException;
import com.gresk.modules.event.domain.exception.VenueNotFoundException;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.event.domain.model.EventStatus;
import com.gresk.modules.event.domain.model.Price;
import com.gresk.modules.event.domain.model.VenueSnapshot;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.modules.event.domain.port.out.VenueCatalogQueryPort;
import com.gresk.modules.promoter.domain.exception.PromoterNotActiveException;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.modules.venue.domain.model.VenueId;
import com.gresk.shared.domain.AccountStatus;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.port.out.AccountStatusPort;
import com.gresk.shared.domain.port.out.ImageStoragePort;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Actualización parcial de un {@code Event} ya creado -- usada tanto por la ficha de venta
 * pública del formulario único de {@code show} (vía {@code MarketplaceListingAdapter}, mientras
 * el listado sigue en DRAFT) como por la edición posterior desde {@code CompleteListingCard}
 * en el frontend, incluso con el evento ya publicado. Nunca sobreescribe con {@code null} un
 * campo no enviado -- ese es el motivo de que cada aplicación esté guardada tras un
 * {@code if (command.x() != null)}.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UpdateEventUseCase {

    private final EventRepository   eventRepository;
    private final ImageStoragePort  imageStorage;
    private final AccountStatusPort accountStatusPort;
    private final VenueCatalogQueryPort venueCatalogQueryPort;

    @Transactional
    public Event execute(UpdateEventCommand command) {
        UUID accountId = UUID.fromString(command.promoterId());
        if (accountStatusPort.getStatus(accountId) != AccountStatus.ACTIVE) {
            throw new PromoterNotActiveException("Promoter account is not active: " + accountId);
        }

        EventId id = EventId.of(command.eventId());
        PromoterId requester = PromoterId.of(command.promoterId());

        Event event = eventRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new EventNotFoundException(command.eventId()));

        if (!event.getPromoterId().equals(requester)) {
            throw new ForbiddenOperationException(
                    "Promoter " + command.promoterId() + " is not the owner of event " + command.eventId());
        }
        if (event.getStatus() == EventStatus.FINISHED || event.getStatus() == EventStatus.CANCELLED) {
            throw new InvalidEventTransitionException(
                    "No se puede editar un evento en estado " + event.getStatus());
        }

        if (command.title() != null) {
            event.rename(command.title());
        }
        if (command.description() != null) {
            event.withDescription(command.description());
        }
        if (command.genres() != null) {
            event.withGenres(command.genres().stream().map(MusicGenre::valueOf)
                    .collect(java.util.stream.Collectors.toSet()));
        }
        if (command.price() != null) {
            String currency = command.currency() != null ? command.currency()
                    : (event.getPrice() != null ? event.getPrice().currency() : "EUR");
            event.withPrice(new Price(command.price(), currency));
        }
        if (command.totalCapacity() != null) {
            event.updateTotalCapacity(command.totalCapacity());
        }
        if (command.eventDate() != null) {
            event.withEventDate(command.eventDate());
        }
        if (command.venueId() != null) {
            var summary = venueCatalogQueryPort.findVenueSummary(UUID.fromString(command.venueId()))
                    .orElseThrow(() -> new VenueNotFoundException(command.venueId()));
            event.withVenue(new VenueSnapshot(new VenueId(summary.venueId()), summary.name(), summary.street(),
                    summary.city(), summary.country(), summary.latitude(), summary.longitude()));
        }
        if (command.artistIds() != null) {
            event.withArtistIds(command.artistIds().stream().map(UUID::fromString).toList());
        }
        if (command.coverImageFile() != null && !command.coverImageFile().isEmpty()) {
            try {
                String assetId = imageStorage.upload(command.coverImageFile(), "events/covers").value();
                event.withCoverImage(AssetId.of(assetId));
            } catch (Exception e) {
                log.warn("Could not upload cover image: {}", e.getMessage());
            }
        }

        return eventRepository.save(event);
    }
}
