package com.gresk.modules.discovery.application.usecase.demand;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.discovery.api.event.CityDemandThresholdReachedEvent;
import com.gresk.modules.discovery.api.event.DemandSignalRaisedEvent;
import com.gresk.modules.discovery.application.command.RaiseDemandSignalCommand;
import com.gresk.modules.discovery.application.dto.RaiseDemandSignalResult;
import com.gresk.modules.discovery.application.port.in.demand.RaiseDemandSignalUseCase;
import com.gresk.modules.discovery.domain.exception.ArtistNotFoundException;
import com.gresk.modules.discovery.domain.exception.DemandVoteRateLimitExceededException;
import com.gresk.modules.discovery.domain.exception.FanCityRequiredException;
import com.gresk.modules.discovery.domain.model.demand.CityDemandThreshold;
import com.gresk.modules.discovery.domain.model.demand.DemandCity;
import com.gresk.modules.discovery.domain.model.demand.DemandSignal;
import com.gresk.modules.discovery.domain.model.demand.DemandVotePolicy;
import com.gresk.modules.discovery.domain.port.out.ArtistDiscoveryProfileRepository;
import com.gresk.modules.discovery.domain.port.out.CityDemandThresholdRepository;
import com.gresk.modules.discovery.domain.port.out.DemandSignalRepository;
import com.gresk.modules.user.api.UserApi;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.port.out.UserTurnPort;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class RaiseDemandSignalService implements RaiseDemandSignalUseCase {

    private static final Duration DAILY_CAP_WINDOW = Duration.ofHours(24);

    private final UserTurnPort turn;
    private final ArtistApi artists;
    private final DemandSignalRepository signals;
    private final CityDemandThresholdRepository thresholds;
    private final ArtistDiscoveryProfileRepository profiles;
    private final FanCityResolver fanCities;
    private final UserApi users;
    private final DemandVotePolicy policy;
    private final ApplicationEventPublisher events;

    @Override
    public RaiseDemandSignalResult execute(RaiseDemandSignalCommand command) {
        ArtistId artistId = command.artistId();
        UserId userId = command.userId();
        turn.take("discovery", userId);
        Optional<DemandSignal> existing = signals.find(artistId, userId);
        if (existing.filter(DemandSignal::isActive).isPresent()) return result(artistId, existing.get().getCity());

        if (artists.find(artistId.value()).isEmpty()) throw new ArtistNotFoundException(artistId);
        policy.assertEligible(profiles.sizeTierOf(artistId));
        if (!policy.isWithinDailyCap(signals.countRaisedByUserSince(userId, Instant.now().minus(DAILY_CAP_WINDOW)))) {
            throw new DemandVoteRateLimitExceededException(policy.dailyVoteCapPerUser());
        }
        DemandCity city = fanCities.resolve(users.get(userId.value())).orElseThrow(FanCityRequiredException::new);
        existing.ifPresent(signal -> signal.raiseAgain(city, command.source()));
        signals.save(existing.orElseGet(() -> DemandSignal.raise(artistId, userId, city, command.source())));

        RaiseDemandSignalResult result = result(artistId, city);
        policy.reachedThreshold(result.activeInCity())
                .ifPresent(threshold -> recordThreshold(artistId, city, threshold, result.activeInCity()));
        events.publishEvent(new DemandSignalRaisedEvent(artistId.value(), userId.value(), city.slug().value(), city.name(),
                city.countryCode(), latitude(city), longitude(city), result.activeInCity(), result.totalActive(),
                command.source().name(), Instant.now()));
        return result;
    }

    private RaiseDemandSignalResult result(ArtistId artistId, DemandCity city) {
        return new RaiseDemandSignalResult(signals.countActive(artistId), signals.countActiveInCity(artistId, city.slug()), city.name());
    }

    private void recordThreshold(ArtistId artistId, DemandCity city, int threshold, long votes) {
        Instant now = Instant.now();
        if (!thresholds.recordIfNew(new CityDemandThreshold(artistId, city.slug(), threshold, votes, now))) return;
        events.publishEvent(new CityDemandThresholdReachedEvent(artistId.value(), city.slug().value(), city.name(), city.countryCode(),
                latitude(city), longitude(city), threshold, votes, now));
    }

    private static Double latitude(DemandCity city) {
        return city.coordinates() == null ? null : city.coordinates().latitude();
    }

    private static Double longitude(DemandCity city) {
        return city.coordinates() == null ? null : city.coordinates().longitude();
    }
}
