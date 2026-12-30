package com.gresk.modules.booking.domain.port.out;

import com.gresk.modules.booking.domain.model.Booking;
import com.gresk.modules.booking.domain.model.BookingId;
import com.gresk.modules.booking.domain.model.BookingStatus;
import com.gresk.modules.booking.domain.model.valueobject.DateRange;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookingRepository {

    Booking save(Booking booking);

    Optional<Booking> findById(BookingId id);

    Optional<Booking> findByIdAndPromoter(BookingId id, PromoterId promoterId);

    List<Booking> findAllByPromoter(Collection<UUID> ids, PromoterId promoterId);

    /** Las opciones y confirmadas de un artista con esta promotora. */
    List<Booking> findActiveByArtist(UUID artistId, PromoterId promoterId);

    /** Por fecha del concierto. {@code status} es {@code null} para todas. */
    PageResult<Booking> findPage(PromoterId promoterId, DateRange range, BookingStatus status, PageQuery page);

    /** Por fecha del concierto. {@code venueId} es {@code null} para todas las salas. */
    List<Booking> findByVenue(PromoterId promoterId, UUID venueId, DateRange range);

    /** Por fecha del concierto. */
    List<Booking> findByArtist(PromoterId promoterId, UUID artistId, DateRange range);

    List<BookingId> findWithHoldExpired(Instant now);
}
