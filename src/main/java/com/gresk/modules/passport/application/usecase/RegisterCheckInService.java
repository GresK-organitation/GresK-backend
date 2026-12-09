package com.gresk.modules.passport.application.usecase;

import com.gresk.modules.passport.application.command.RegisterCheckInCommand;
import com.gresk.modules.passport.application.event.StampEarnedEvent;
import com.gresk.modules.passport.domain.model.CulturalBadge;
import com.gresk.modules.passport.domain.model.DigitalPassport;
import com.gresk.modules.passport.domain.model.Stamp;
import com.gresk.modules.passport.domain.model.valueobject.BadgeType;
import com.gresk.modules.passport.domain.model.valueobject.LoyaltyLevel;
import com.gresk.modules.passport.domain.model.valueobject.StampArtwork;
import com.gresk.modules.passport.domain.port.out.CulturalBadgeRepositoryPort;
import com.gresk.modules.passport.domain.port.out.EarlyDiscoveryPort;
import com.gresk.modules.passport.domain.port.out.EventStampInfoPort;
import com.gresk.modules.passport.domain.port.out.EventStampInfoPort.EventStampInfo;
import com.gresk.modules.passport.domain.port.out.PassportRepositoryPort;
import com.gresk.modules.passport.domain.port.out.StampRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * MVP: sin geolocalización ni motor de badges configurable (ver auditoría de gamificación,
 * sección "Propuestas de mejora para el MVP"). El check-in solo llega aquí a través de un
 * ticket escaneado en puerta (ver TicketUsedEvent), nunca desde la compra.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class RegisterCheckInService {

    private static final int LOCAL_GUARDIAN_CAPACITY_THRESHOLD = 300;
    private static final long LOCAL_GUARDIAN_MIN_STAMPS = 3;
    private static final long NOMAD_MIN_CITIES = 3;

    private final PassportRepositoryPort passportRepository;
    private final StampRepositoryPort stampRepository;
    private final CulturalBadgeRepositoryPort badgeRepository;
    private final EventStampInfoPort eventStampInfoPort;
    private final EarlyDiscoveryPort earlyDiscoveryPort;
    private final ApplicationEventPublisher eventPublisher;

    public void handle(RegisterCheckInCommand command) {
        if (stampRepository.existsByTicketId(command.ticketId())) {
            return;
        }

        EventStampInfo info = eventStampInfoPort.fetch(command.eventId());
        StampArtwork artwork = new StampArtwork(
                info.posterAssetId(), info.eventTitle(), info.venueName(), info.venueCity(), info.eventDate());

        Stamp stamp = Stamp.issue(command.userId(), command.ticketId(), command.eventId(),
                info.venueId(), info.capacity(), artwork);
        stampRepository.save(stamp);

        DigitalPassport passport = passportRepository.findByUserId(command.userId())
                .orElseGet(() -> DigitalPassport.createFor(command.userId()));
        long activeCount = stampRepository.countActiveByUserId(command.userId());
        passport.applyLevel(LoyaltyLevel.resolveFor(activeCount));
        passportRepository.save(passport);

        evaluateBadges(command.userId(), command.eventId(), info.eventDate());

        eventPublisher.publishEvent(new StampEarnedEvent(this, stamp.getId(), command.userId(), command.eventId()));
    }

    private void evaluateBadges(java.util.UUID userId, java.util.UUID eventId, java.time.Instant eventDate) {
        long activeCount = stampRepository.countActiveByUserId(userId);
        awardIfEligible(userId, BadgeType.FIRST_CONCERT, activeCount >= 1, "Primer sello registrado en el pasaporte");

        long localCount = stampRepository.countActiveByUserIdAndCapacityAtMost(userId, LOCAL_GUARDIAN_CAPACITY_THRESHOLD);
        awardIfEligible(userId, BadgeType.LOCAL_GUARDIAN, localCount >= LOCAL_GUARDIAN_MIN_STAMPS,
                localCount + " conciertos en salas de aforo <= " + LOCAL_GUARDIAN_CAPACITY_THRESHOLD);

        long cityCount = stampRepository.countDistinctActiveCitiesByUserId(userId);
        awardIfEligible(userId, BadgeType.NOMAD, cityCount >= NOMAD_MIN_CITIES,
                cityCount + " ciudades distintas visitadas");

        awardIfEligible(userId, BadgeType.EARLY_DISCOVERER,
                earlyDiscoveryPort.hasUndergroundDiscoveryBefore(userId, eventId, eventDate),
                "Viste en directo a un artista del Subsuelo que descubriste antes en Explora");
    }

    private void awardIfEligible(java.util.UUID userId, BadgeType type, boolean eligible, String criteria) {
        if (eligible && !badgeRepository.existsByUserIdAndType(userId, type)) {
            badgeRepository.save(CulturalBadge.award(userId, type, criteria));
        }
    }
}
