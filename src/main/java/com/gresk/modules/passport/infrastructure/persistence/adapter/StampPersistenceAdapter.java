package com.gresk.modules.passport.infrastructure.persistence.adapter;

import com.gresk.modules.passport.domain.model.Stamp;
import com.gresk.modules.passport.domain.model.StampArtwork;
import com.gresk.modules.passport.domain.model.StampStatus;
import com.gresk.modules.passport.domain.port.out.StampRepository;
import com.gresk.modules.passport.infrastructure.persistence.mapper.PassportEntityMapper;
import com.gresk.modules.passport.infrastructure.persistence.repository.PassportStampJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StampPersistenceAdapter implements StampRepository {

    private final PassportStampJpaRepository jpa;
    private final PassportEntityMapper mapper;
    private final JdbcClient jdbc;

    @Override
    @Transactional
    public boolean saveIfAbsent(Stamp stamp) {
        StampArtwork artwork = stamp.getArtwork();
        return jdbc.sql("""
                        INSERT INTO passport_stamps (id, user_id, ticket_id, event_id, venue_id, venue_capacity_snapshot, poster_asset_id,
                                                     event_title, venue_name, venue_city, event_date, issued_at, status)
                        VALUES (:id, :user, :ticket, :event, :venue, :capacity, :poster, :title, :venueName, :city, :date, :issued, :status)
                        ON CONFLICT (ticket_id) DO NOTHING""")
                .param("id", stamp.getId()).param("user", stamp.getUserId()).param("ticket", stamp.getTicketId())
                .param("event", stamp.getEventId()).param("venue", stamp.getVenueId()).param("capacity", stamp.getVenueCapacity())
                .param("poster", artwork.posterAssetId()).param("title", artwork.eventTitle()).param("venueName", artwork.venueName())
                .param("city", artwork.venueCity()).param("date", timestamp(artwork.eventDate())).param("issued", timestamp(stamp.getIssuedAt()))
                .param("status", stamp.getStatus().name()).update() > 0;
    }

    @Override
    @Transactional
    public void save(Stamp stamp) {
        jpa.findById(stamp.getId()).ifPresent(saved -> {
            saved.update(stamp.getStatus(), stamp.getRevocationReason());
            jpa.save(saved);
        });
    }

    @Override
    public Optional<Stamp> findById(UUID stampId) {
        return jpa.findById(stampId).map(mapper::toDomain);
    }

    @Override
    public List<Stamp> findActive(UUID userId) {
        return jpa.findByUserIdAndStatusOrderByIssuedAtDescIdDesc(userId, StampStatus.ACTIVE).stream().map(mapper::toDomain).toList();
    }

    @Override
    public long countActive(UUID userId) {
        return jpa.countByUserIdAndStatus(userId, StampStatus.ACTIVE);
    }

    @Override
    public long countActiveInVenuesUpTo(UUID userId, int capacity) {
        return jpa.countByUserIdAndStatusAndVenueCapacityLessThanEqual(userId, StampStatus.ACTIVE, capacity);
    }

    @Override
    public long countActiveCities(UUID userId) {
        return jpa.countCities(userId, StampStatus.ACTIVE);
    }

    private static Timestamp timestamp(Instant instant) {
        return instant == null ? null : Timestamp.from(instant);
    }
}
