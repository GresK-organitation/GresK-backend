package com.gresk.modules.booking.infrastructure.persistence.adapter;

import com.gresk.modules.booking.domain.model.Booking;
import com.gresk.modules.booking.domain.model.BookingId;
import com.gresk.modules.booking.domain.model.BookingStatus;
import com.gresk.modules.booking.domain.model.valueobject.DateRange;
import com.gresk.modules.booking.domain.port.out.BookingRepository;
import com.gresk.modules.booking.infrastructure.persistence.entity.BookingEntity;
import com.gresk.modules.booking.infrastructure.persistence.mapper.BookingEntityMapper;
import com.gresk.modules.booking.infrastructure.persistence.repository.BookingJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookingPersistenceAdapter implements BookingRepository {

    private static final Sort BY_DATE = Sort.by("eventDate", "id");

    private final BookingJpaRepository jpa;
    private final BookingEntityMapper mapper;

    @Override
    @Transactional
    public Booking save(Booking booking) {
        BookingEntity changed = mapper.toEntity(booking);
        BookingEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Booking> findById(BookingId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public Optional<Booking> findByIdAndPromoter(BookingId id, PromoterId promoterId) {
        return jpa.findByIdAndPromoterId(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public List<Booking> findAllByPromoter(Collection<UUID> ids, PromoterId promoterId) {
        return toDomain(jpa.findByIdInAndPromoterId(ids, promoterId.value()));
    }

    @Override
    public List<Booking> findActiveByArtist(UUID artistId, PromoterId promoterId) {
        return toDomain(jpa.findByArtistIdAndPromoterIdAndStatusIn(artistId, promoterId.value(), BookingStatus.ACTIVE));
    }

    @Override
    public PageResult<Booking> findPage(PromoterId promoterId, DateRange range, BookingStatus status, PageQuery page) {
        Pageable pageable = Pages.toPageable(page, BY_DATE);
        Page<BookingEntity> found = status == null
                ? jpa.findByPromoterIdAndEventDateBetween(promoterId.value(), range.from(), range.to(), pageable)
                : jpa.findByPromoterIdAndStatusAndEventDateBetween(promoterId.value(), status, range.from(), range.to(), pageable);
        return Pages.toResult(found, page, mapper::toDomain);
    }

    @Override
    public List<Booking> findByVenue(PromoterId promoterId, UUID venueId, DateRange range) {
        return toDomain(venueId == null
                ? jpa.findByPromoterIdAndEventDateBetween(promoterId.value(), range.from(), range.to(), BY_DATE)
                : jpa.findByPromoterIdAndVenueIdAndEventDateBetween(promoterId.value(), venueId, range.from(), range.to(), BY_DATE));
    }

    @Override
    public List<Booking> findByArtist(PromoterId promoterId, UUID artistId, DateRange range) {
        return toDomain(jpa.findByPromoterIdAndArtistIdAndEventDateBetween(promoterId.value(), artistId, range.from(), range.to(), BY_DATE));
    }

    @Override
    public List<BookingId> findWithHoldExpired(Instant now) {
        return jpa.findIdsWithHoldExpired(now).stream().map(BookingId::new).toList();
    }

    private List<Booking> toDomain(List<BookingEntity> found) {
        return found.stream().map(mapper::toDomain).toList();
    }
}
