package com.gresk.modules.booking.application.usecase;

import com.gresk.modules.booking.application.port.in.CheckExclusivityUseCase;
import com.gresk.modules.booking.application.query.CheckExclusivityQuery;
import com.gresk.modules.booking.domain.model.Booking;
import com.gresk.modules.booking.domain.port.out.BookingRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CheckExclusivityService implements CheckExclusivityUseCase {

    private final BookingRepository bookings;

    @Override
    public List<Booking> execute(CheckExclusivityQuery query) {
        return bookings.findActiveByArtist(query.artistId(), PromoterId.of(query.promoterId())).stream()
                .filter(booking -> !booking.getId().value().equals(query.excludeBookingId()))
                .filter(booking -> booking.conflictsWith(query.venue(), query.eventDate(), query.exclusivity()))
                .toList();
    }
}
