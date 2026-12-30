package com.gresk.modules.discovery.application.usecase.collection;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.discovery.application.dto.RegisteredDiscovery;
import com.gresk.modules.discovery.application.port.in.collection.RegisterDiscoveryUseCase;
import com.gresk.modules.discovery.domain.exception.ArtistNotFoundException;
import com.gresk.modules.discovery.domain.exception.DailyDiscoveryCapExceededException;
import com.gresk.modules.discovery.domain.model.collection.DiscoverySource;
import com.gresk.modules.discovery.domain.model.collection.UserArtistDiscovery;
import com.gresk.modules.discovery.domain.port.out.ArtistDiscoveryProfileRepository;
import com.gresk.modules.discovery.domain.port.out.UserArtistDiscoveryRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.port.out.UserTurnPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class RegisterDiscoveryService implements RegisterDiscoveryUseCase {

    static final int DAILY_CAP = 50;

    private final UserTurnPort turn;
    private final UserArtistDiscoveryRepository discoveries;
    private final ArtistDiscoveryProfileRepository profiles;
    private final ArtistApi artists;
    private final UserDiscoveryViews views;

    @Override
    public RegisteredDiscovery execute(UserId userId, ArtistId artistId, DiscoverySource source) {
        turn.take("discovery", userId);
        Optional<UserArtistDiscovery> existing = discoveries.find(userId, artistId);
        existing.ifPresent(discovery -> discovery.addSource(source));
        UserArtistDiscovery discovery = existing.orElseGet(() -> discover(userId, artistId, source));
        discoveries.save(discovery);
        return new RegisteredDiscovery(views.of(userId, List.of(discovery)).getFirst(), existing.isEmpty());
    }

    private UserArtistDiscovery discover(UserId userId, ArtistId artistId, DiscoverySource source) {
        if (artists.find(artistId.value()).isEmpty()) throw new ArtistNotFoundException(artistId);
        if (discoveries.countDiscoveredSince(userId, Instant.now().minus(24, ChronoUnit.HOURS)) >= DAILY_CAP) {
            throw new DailyDiscoveryCapExceededException(DAILY_CAP);
        }
        return UserArtistDiscovery.discover(userId, artistId, profiles.sizeTierOf(artistId), source);
    }
}
