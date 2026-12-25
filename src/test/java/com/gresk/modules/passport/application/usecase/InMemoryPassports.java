package com.gresk.modules.passport.application.usecase;

import com.gresk.modules.passport.domain.model.DigitalPassport;
import com.gresk.modules.passport.domain.model.EarlyAccessConfig;
import com.gresk.modules.passport.domain.model.EarlyAccessRedemption;
import com.gresk.modules.passport.domain.model.Stamp;
import com.gresk.modules.passport.domain.port.out.EarlyAccessRepository;
import com.gresk.modules.passport.domain.port.out.PassportRepository;
import com.gresk.modules.passport.domain.port.out.StampRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Pasaportes, sellos y accesos anticipados, en memoria. */
class InMemoryPassports implements PassportRepository, StampRepository, EarlyAccessRepository {

    private final Map<UUID, DigitalPassport> passports = new HashMap<>();
    private final Map<UUID, Stamp> stampsByTicket = new LinkedHashMap<>();
    private final Map<UUID, EarlyAccessConfig> configs = new HashMap<>();
    private final List<EarlyAccessRedemption> redemptions = new ArrayList<>();

    @Override
    public Optional<DigitalPassport> findByUser(UUID userId) {
        return Optional.ofNullable(passports.get(userId));
    }

    @Override
    public void save(DigitalPassport passport) {
        passports.put(passport.getUserId(), passport);
    }

    @Override
    public boolean saveIfAbsent(Stamp stamp) {
        return stampsByTicket.putIfAbsent(stamp.getTicketId(), stamp) == null;
    }

    @Override
    public void save(Stamp stamp) {
        stampsByTicket.put(stamp.getTicketId(), stamp);
    }

    @Override
    public Optional<Stamp> findById(UUID stampId) {
        return stampsByTicket.values().stream().filter(stamp -> stamp.getId().equals(stampId)).findFirst();
    }

    @Override
    public List<Stamp> findActive(UUID userId) {
        return stampsByTicket.values().stream().filter(stamp -> stamp.isActive() && stamp.getUserId().equals(userId)).toList();
    }

    @Override
    public long countActive(UUID userId) {
        return findActive(userId).size();
    }

    @Override
    public long countActiveInVenuesUpTo(UUID userId, int capacity) {
        return findActive(userId).stream().filter(stamp -> stamp.getVenueCapacity() <= capacity).count();
    }

    @Override
    public long countActiveCities(UUID userId) {
        return findActive(userId).stream().map(stamp -> stamp.getArtwork().venueCity()).filter(Objects::nonNull).distinct().count();
    }

    @Override
    public void save(EarlyAccessConfig config) {
        configs.put(config.eventId(), config);
    }

    @Override
    public Optional<EarlyAccessConfig> findConfig(UUID eventId) {
        return Optional.ofNullable(configs.get(eventId));
    }

    @Override
    public Optional<EarlyAccessConfig> lockConfig(UUID eventId) {
        return Optional.ofNullable(configs.get(eventId));
    }

    @Override
    public boolean hasRedeemed(UUID userId, UUID eventId) {
        return redemptions.stream().anyMatch(redemption -> redemption.userId().equals(userId) && redemption.eventId().equals(eventId));
    }

    @Override
    public long countRedemptions(UUID eventId) {
        return redemptions.stream().filter(redemption -> redemption.eventId().equals(eventId)).count();
    }

    @Override
    public boolean saveIfAbsent(EarlyAccessRedemption redemption) {
        return !hasRedeemed(redemption.userId(), redemption.eventId()) && redemptions.add(redemption);
    }
}
