package com.gresk.modules.booking.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.artist.api.ArtistView;
import com.gresk.modules.booking.application.dto.BookingDetails;
import com.gresk.modules.booking.domain.exception.BookingNotFoundException;
import com.gresk.modules.booking.domain.model.Booking;
import com.gresk.modules.booking.domain.model.BookingId;
import com.gresk.modules.booking.domain.port.out.BookingRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/** Busca y cambia las reservas de una promotora, y les añade el nombre del artista. */
@Component
@RequiredArgsConstructor
class OwnedBookings {

    private final BookingRepository bookings;
    private final ArtistApi artists;

    /** Si es de otra promotora, como si no existiera. */
    Booking find(UUID bookingId, UUID promoterId) {
        return bookings.findByIdAndPromoter(new BookingId(bookingId), PromoterId.of(promoterId))
                .orElseThrow(() -> new BookingNotFoundException(bookingId));
    }

    BookingDetails change(UUID bookingId, UUID promoterId, Consumer<Booking> change) {
        Booking booking = find(bookingId, promoterId);
        change.accept(booking);
        return details(bookings.save(booking));
    }

    BookingDetails details(Booking booking) {
        return details(List.of(booking)).getFirst();
    }

    /** Los nombres se piden todos de una vez. */
    List<BookingDetails> details(List<Booking> found) {
        if (found.isEmpty()) return List.of();
        Map<UUID, String> names = artists.findAll(found.stream().map(Booking::getArtistId).collect(Collectors.toSet())).stream()
                .collect(Collectors.toMap(ArtistView::id, ArtistView::name));
        return found.stream().map(booking -> new BookingDetails(booking, names.get(booking.getArtistId()))).toList();
    }
}
