package com.gresk.modules.passport.application.usecase;

import com.gresk.modules.passport.domain.model.BadgeType;
import com.gresk.modules.passport.domain.model.CulturalBadge;
import com.gresk.modules.passport.domain.model.Stamp;
import com.gresk.modules.passport.domain.port.out.BadgeRepository;
import com.gresk.modules.passport.domain.port.out.EarlyDiscoveryPort;
import com.gresk.modules.passport.domain.port.out.StampRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

/** Da las insignias que un fan se ha ganado con su último sello. */
@Component
@RequiredArgsConstructor
class BadgeAwards {

    private static final int SMALL_VENUE_CAPACITY = 300;
    private static final long SMALL_VENUES_NEEDED = 3;
    private static final long CITIES_NEEDED = 3;

    private final StampRepository stamps;
    private final BadgeRepository badges;
    private final EarlyDiscoveryPort discoveries;

    void award(Stamp stamp) {
        UUID user = stamp.getUserId();
        give(user, BadgeType.FIRST_CONCERT, "Primer sello registrado en el pasaporte");

        long smallVenues = stamps.countActiveInVenuesUpTo(user, SMALL_VENUE_CAPACITY);
        if (smallVenues >= SMALL_VENUES_NEEDED) {
            give(user, BadgeType.LOCAL_GUARDIAN, smallVenues + " conciertos en salas de aforo <= " + SMALL_VENUE_CAPACITY);
        }
        long cities = stamps.countActiveCities(user);
        if (cities >= CITIES_NEEDED) give(user, BadgeType.NOMAD, cities + " ciudades distintas visitadas");

        Instant concert = stamp.getArtwork().eventDate();
        if (concert != null && discoveries.hasUndergroundDiscoveryBefore(user, stamp.getEventId(), concert)) {
            give(user, BadgeType.EARLY_DISCOVERER, "Viste en directo a un artista del Subsuelo que descubriste antes en Explora");
        }
    }

    private void give(UUID user, BadgeType type, String criteria) {
        badges.saveIfAbsent(CulturalBadge.award(user, type, criteria));
    }
}
