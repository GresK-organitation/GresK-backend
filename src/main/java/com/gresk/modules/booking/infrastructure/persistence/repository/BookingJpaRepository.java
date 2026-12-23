package com.gresk.modules.booking.infrastructure.persistence.repository;

import com.gresk.modules.booking.domain.model.BookingStatus;
import com.gresk.modules.booking.infrastructure.persistence.entity.BookingEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookingJpaRepository extends JpaRepository<BookingEntity, UUID> {

    Optional<BookingEntity> findByIdAndPromoterId(UUID id, UUID promoterId);

    List<BookingEntity> findByIdInAndPromoterId(Collection<UUID> ids, UUID promoterId);

    List<BookingEntity> findByArtistIdAndPromoterIdAndStatusIn(UUID artistId, UUID promoterId, Collection<BookingStatus> statuses);

    Page<BookingEntity> findByPromoterIdAndEventDateBetween(UUID promoterId, Instant from, Instant to, Pageable page);

    Page<BookingEntity> findByPromoterIdAndStatusAndEventDateBetween(UUID promoterId, BookingStatus status, Instant from, Instant to,
                                                                     Pageable page);

    List<BookingEntity> findByPromoterIdAndEventDateBetween(UUID promoterId, Instant from, Instant to, Sort sort);

    List<BookingEntity> findByPromoterIdAndVenueIdAndEventDateBetween(UUID promoterId, UUID venueId, Instant from, Instant to, Sort sort);

    List<BookingEntity> findByPromoterIdAndArtistIdAndEventDateBetween(UUID promoterId, UUID artistId, Instant from, Instant to, Sort sort);

    @Query("SELECT b.id FROM BookingEntity b WHERE b.status IN (HOLD_1, HOLD_2) AND b.holdExpiresAt <= :now ORDER BY b.holdExpiresAt")
    List<UUID> findIdsWithHoldExpired(@Param("now") Instant now);
}
