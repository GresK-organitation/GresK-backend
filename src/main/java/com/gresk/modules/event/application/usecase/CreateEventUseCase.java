package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.domain.exception.VenueNotFoundException;
import com.gresk.modules.event.domain.model.*;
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

@Service
@RequiredArgsConstructor
@Slf4j
public class CreateEventUseCase {

    private final EventRepository eventRepository;
    private final ImageStoragePort imageStorage;
    private final AccountStatusPort accountStatusPort;
    private final VenueCatalogQueryPort venueCatalogQueryPort;

    @Transactional
    public Event execute(CreateEventCommand command) {
        UUID accountId = UUID.fromString(command.promoterId());
        if (accountStatusPort.getStatus(accountId) != AccountStatus.ACTIVE) {
            throw new PromoterNotActiveException("Promoter account is not active: " + accountId);
        }

        PromoterId promoterId = PromoterId.of(command.promoterId());
        Event event = Event.create(command.title(), promoterId);

        String coverImageAssetId = null;
        if (command.coverImageFile() != null && !command.coverImageFile().isEmpty()) {
            try {
                coverImageAssetId = imageStorage.upload(command.coverImageFile(), "events/covers").value();
            } catch (Exception e) {
                log.warn("Could not upload cover image: {}", e.getMessage());
            }
        }

        if (command.genres() != null && !command.genres().isEmpty()) {
            event.withGenres(command.genres().stream().map(MusicGenre::valueOf)
                    .collect(java.util.stream.Collectors.toSet()));
        }
        if (command.amount() != null) {
            event.withPrice(new Price(command.amount(), command.currency()));
        }
        if (command.totalCapacity() != null) {
            event.withCapacity(Capacity.of(command.totalCapacity()));
        }
        if (command.eventDate() != null) {
            event.withEventDate(command.eventDate());
        }
        if (command.venueId() != null) {
            event.withVenue(resolveVenueSnapshot(command.venueId()));
        }
        if (command.revealAt() != null) {
            event.withRevealAt(command.revealAt());
        }
        if (coverImageAssetId != null && !coverImageAssetId.isBlank()) {
            event.withCoverImage(AssetId.of(coverImageAssetId));
        }
        if (command.artistIds() != null && !command.artistIds().isEmpty()) {
            event.withArtistIds(command.artistIds().stream().map(UUID::fromString).toList());
        }
        if (command.description() != null) {
            event.withDescription(command.description());
        }
        if (Boolean.TRUE.equals(command.flashDealEnabled())) {
            event.configureFlashDeal(
                    true,
                    command.flashDealHoursThreshold(),
                    command.flashDealDiscountPercent()
            );
        }

        return eventRepository.save(event);
    }

    private VenueSnapshot resolveVenueSnapshot(String venueId) {
        var summary = venueCatalogQueryPort.findVenueSummary(UUID.fromString(venueId))
                .orElseThrow(() -> new VenueNotFoundException(venueId));
        return new VenueSnapshot(new VenueId(summary.venueId()), summary.name(), summary.street(),
                summary.city(), summary.country(), summary.latitude(), summary.longitude());
    }
}
