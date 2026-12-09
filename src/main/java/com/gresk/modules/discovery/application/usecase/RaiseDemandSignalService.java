package com.gresk.modules.discovery.application.usecase;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.application.command.RaiseDemandSignalCommand;
import com.gresk.modules.discovery.application.dto.RaiseDemandSignalResult;
import com.gresk.modules.discovery.application.event.CityDemandThresholdReachedEvent;
import com.gresk.modules.discovery.application.event.DemandSignalRaisedEvent;
import com.gresk.modules.discovery.domain.exception.DemandVoteRateLimitExceededException;
import com.gresk.modules.discovery.domain.model.ArtistDiscoveryProfile;
import com.gresk.modules.discovery.domain.model.DemandVotePolicy;
import com.gresk.modules.discovery.domain.model.CityDemandThreshold;
import com.gresk.modules.discovery.domain.model.DemandSignal;
import com.gresk.modules.discovery.domain.model.SizeTier;
import com.gresk.modules.discovery.domain.model.valueobject.CitySlug;
import com.gresk.modules.discovery.domain.model.valueobject.DemandCity;
import com.gresk.modules.discovery.domain.port.out.ArtistDiscoveryProfileRepository;
import com.gresk.modules.discovery.domain.port.out.CityDemandThresholdRepository;
import com.gresk.modules.discovery.domain.port.out.CityResolverPort;
import com.gresk.modules.discovery.domain.port.out.DemandSignalRepository;
import com.gresk.modules.discovery.domain.port.out.UserLocation;
import com.gresk.modules.discovery.domain.port.out.UserProfilePort;
import com.gresk.modules.user.domain.exception.UserNotFoundException;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/**
 * Levanta (o reactiva) la señal de demanda de un usuario para un artista
 * en su ciudad actual. Comprueba elegibilidad del artista, tope diario de
 * votos por usuario, y dispara alertas de demanda cuando una ciudad cruza
 * un umbral configurado.
 */
@Service
@RequiredArgsConstructor
public class RaiseDemandSignalService {

    private static final int DAILY_CAP_WINDOW_HOURS = 24;

    private final DemandSignalRepository demandSignalRepository;
    private final ArtistDiscoveryProfileRepository artistDiscoveryProfileRepository;
    private final UserProfilePort userProfilePort;
    private final CityResolverPort cityResolverPort;
    private final CityDemandThresholdRepository cityDemandThresholdRepository;
    private final DemandVotePolicy demandVotePolicy;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public RaiseDemandSignalResult handle(RaiseDemandSignalCommand command) {
        ArtistId artistId = command.artistId();
        UserId userId = command.userId();

        SizeTier tier = artistDiscoveryProfileRepository.findByArtistId(artistId)
                .map(ArtistDiscoveryProfile::getSizeTier)
                .orElse(SizeTier.NO_SPOTIFY);
        demandVotePolicy.assertEligible(tier);

        Instant since = Instant.now().minus(DAILY_CAP_WINDOW_HOURS, ChronoUnit.HOURS);
        long votesRaisedToday = demandSignalRepository.countRaisedByUserSince(userId, since);
        if (!demandVotePolicy.isWithinDailyCap(votesRaisedToday)) {
            throw new DemandVoteRateLimitExceededException(userId);
        }

        UserLocation location = userProfilePort.findLocationByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        DemandCity demandCity = cityResolverPort.resolve(location.city())
                .map(geoCity -> DemandCity.of(location.city(), geoCity))
                .orElseGet(() -> DemandCity.fromRaw(location.city()));

        Optional<DemandSignal> existing = demandSignalRepository.findByArtistAndUser(artistId, userId);

        if (existing.isPresent() && existing.get().isActive()) {
            DemandSignal signal = existing.get();
            long totalActive = demandSignalRepository.countActiveByArtist(artistId);
            long cityActive = demandSignalRepository.countActiveByArtistAndCity(artistId, signal.getCity().slug());
            return new RaiseDemandSignalResult(true, totalActive, cityActive, signal.getCity().rawValue());
        }

        CitySlug targetCitySlug = demandCity.slug();
        long cityActiveBefore = demandSignalRepository.countActiveByArtistAndCity(artistId, targetCitySlug);

        DemandSignal signal;
        if (existing.isPresent()) {
            signal = existing.get();
            signal.reactivate(demandCity, command.source());
        } else {
            signal = DemandSignal.create(artistId, userId, demandCity, command.source());
        }
        signal = demandSignalRepository.save(signal);

        long cityActiveAfter = demandSignalRepository.countActiveByArtistAndCity(artistId, targetCitySlug);
        long totalActiveCount = demandSignalRepository.countActiveByArtist(artistId);

        demandVotePolicy.crossedThreshold(cityActiveBefore, cityActiveAfter).ifPresent(threshold -> {
            if (!cityDemandThresholdRepository.exists(artistId, targetCitySlug, threshold)) {
                cityDemandThresholdRepository.save(
                        CityDemandThreshold.create(artistId, targetCitySlug, threshold, cityActiveAfter));
                eventPublisher.publishEvent(new CityDemandThresholdReachedEvent(
                        this, artistId.value(), targetCitySlug.value(), demandCity.rawValue(),
                        demandCity.countryCode(),
                        demandCity.approxCoordinates() != null ? demandCity.approxCoordinates().latitude() : null,
                        demandCity.approxCoordinates() != null ? demandCity.approxCoordinates().longitude() : null,
                        threshold, cityActiveAfter, Instant.now()));
            }
        });

        eventPublisher.publishEvent(new DemandSignalRaisedEvent(
                this, artistId.value(), userId.value(), targetCitySlug.value(), demandCity.rawValue(),
                demandCity.countryCode(),
                demandCity.approxCoordinates() != null ? demandCity.approxCoordinates().latitude() : null,
                demandCity.approxCoordinates() != null ? demandCity.approxCoordinates().longitude() : null,
                cityActiveAfter, totalActiveCount, command.source().name(), Instant.now()));

        return new RaiseDemandSignalResult(true, totalActiveCount, cityActiveAfter, demandCity.rawValue());
    }
}
