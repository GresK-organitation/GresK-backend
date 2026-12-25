package com.gresk.modules.discovery.application.usecase;

import com.gresk.modules.discovery.domain.model.collection.UserArtistDiscovery;
import com.gresk.modules.discovery.domain.model.demand.CityDemandThreshold;
import com.gresk.modules.discovery.domain.model.demand.DemandSignal;
import com.gresk.modules.discovery.domain.model.demand.DemandSignalId;
import com.gresk.modules.discovery.domain.model.profile.ArtistDiscoveryProfile;
import com.gresk.modules.discovery.domain.port.out.ArtistDiscoveryProfileRepository;
import com.gresk.modules.discovery.domain.port.out.DemandSignalRepository;
import com.gresk.modules.discovery.domain.port.out.UserArtistDiscoveryRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.valueobject.CitySlug;

import java.time.Instant;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

/** Los puertos de persistencia de discovery en memoria. */
public final class InMemoryDiscovery {

    public final Profiles profiles = new Profiles();
    public final Signals signals = new Signals();
    public final Discoveries discoveries = new Discoveries();
    public final Set<String> thresholds = new HashSet<>();

    public boolean recordThreshold(CityDemandThreshold threshold) {
        return thresholds.add(threshold.artistId() + "/" + threshold.citySlug() + "/" + threshold.threshold());
    }

    public static final class Profiles implements ArtistDiscoveryProfileRepository {

        private final Map<ArtistId, ArtistDiscoveryProfile> saved = new HashMap<>();

        @Override
        public void save(ArtistDiscoveryProfile profile) {
            saved.put(profile.artistId(), profile);
        }

        @Override
        public Optional<ArtistDiscoveryProfile> findByArtistId(ArtistId artistId) {
            return Optional.ofNullable(saved.get(artistId));
        }

        @Override
        public List<ArtistDiscoveryProfile> findAllByArtistIds(Collection<ArtistId> artistIds) {
            return artistIds.stream().map(saved::get).filter(Objects::nonNull).toList();
        }
    }

    public static final class Signals implements DemandSignalRepository {

        private final Map<DemandSignalId, DemandSignal> saved = new HashMap<>();

        @Override
        public void save(DemandSignal signal) {
            saved.put(signal.getId(), signal);
        }

        @Override
        public Optional<DemandSignal> find(ArtistId artistId, UserId userId) {
            return saved.values().stream().filter(s -> s.getArtistId().equals(artistId) && s.getUserId().equals(userId)).findFirst();
        }

        private Stream<DemandSignal> active(ArtistId artistId) {
            return saved.values().stream().filter(s -> s.getArtistId().equals(artistId) && s.isActive());
        }

        @Override
        public long countActive(ArtistId artistId) {
            return active(artistId).count();
        }

        @Override
        public long countActiveInCity(ArtistId artistId, CitySlug city) {
            return active(artistId).filter(s -> s.getCity().slug().equals(city)).count();
        }

        @Override
        public long countActiveFirstRaisedBetween(ArtistId artistId, Instant from, Instant to) {
            return active(artistId).filter(s -> !s.getFirstRaisedAt().isBefore(from) && !s.getFirstRaisedAt().isAfter(to)).count();
        }

        @Override
        public long countRaisedByUserSince(UserId userId, Instant since) {
            return saved.values().stream().filter(s -> s.getUserId().equals(userId) && s.getRaisedAt().isAfter(since)).count();
        }

        @Override
        public boolean existsActive(ArtistId artistId, UserId userId) {
            return find(artistId, userId).filter(DemandSignal::isActive).isPresent();
        }
    }

    public static final class Discoveries implements UserArtistDiscoveryRepository {

        private final Map<UUID, UserArtistDiscovery> saved = new LinkedHashMap<>();

        @Override
        public void save(UserArtistDiscovery discovery) {
            saved.put(discovery.getId(), discovery);
        }

        @Override
        public Optional<UserArtistDiscovery> find(UserId userId, ArtistId artistId) {
            return saved.values().stream().filter(d -> d.getUserId().equals(userId) && d.getArtistId().equals(artistId)).findFirst();
        }

        @Override
        public PageResult<UserArtistDiscovery> findByUser(UserId userId, PageQuery page) {
            List<UserArtistDiscovery> all = saved.values().stream().filter(d -> d.getUserId().equals(userId)).toList();
            return new PageResult<>(all.stream().skip(page.offset()).limit(page.size()).toList(), page, all.size());
        }

        @Override
        public long countDiscoveredSince(UserId userId, Instant since) {
            return saved.values().stream().filter(d -> d.getUserId().equals(userId) && d.getDiscoveredAt().isAfter(since)).count();
        }
    }
}
