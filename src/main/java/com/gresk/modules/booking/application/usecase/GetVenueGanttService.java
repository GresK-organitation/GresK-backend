package com.gresk.modules.booking.application.usecase;

import com.gresk.modules.booking.application.dto.BookingDetails;
import com.gresk.modules.booking.application.dto.VenueSchedule;
import com.gresk.modules.booking.application.port.in.GetVenueGanttUseCase;
import com.gresk.modules.booking.application.query.VenueGanttQuery;
import com.gresk.modules.booking.domain.model.Booking;
import com.gresk.modules.booking.domain.model.valueobject.VenueRef;
import com.gresk.modules.booking.domain.port.out.BookingRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

/** Una sala sin ficha se reconoce por su nombre y su ciudad. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetVenueGanttService implements GetVenueGanttUseCase {

    private final BookingRepository bookings;
    private final OwnedBookings ownedBookings;

    @Override
    public List<VenueSchedule> execute(VenueGanttQuery query) {
        List<Booking> found = bookings.findByVenue(PromoterId.of(query.promoterId()), query.venueId(), query.range());
        return ownedBookings.details(found).stream()
                .collect(Collectors.groupingBy(details -> venueKey(details.booking().getVenue()), LinkedHashMap::new, Collectors.toList()))
                .values().stream().map(GetVenueGanttService::toSchedule).toList();
    }

    private static Object venueKey(VenueRef venue) {
        return venue.venueId() != null ? venue.venueId() : List.of(venue.name(), venue.territory().city());
    }

    private static VenueSchedule toSchedule(List<BookingDetails> sameVenue) {
        VenueRef venue = sameVenue.getFirst().booking().getVenue();
        return new VenueSchedule(venue.venueId(), venue.name(), sameVenue);
    }
}
