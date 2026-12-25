package com.gresk.modules.booking.application.usecase;

import com.gresk.modules.booking.api.BookingApi;
import com.gresk.modules.booking.api.BookingView;
import com.gresk.modules.booking.domain.model.Booking;
import com.gresk.modules.booking.domain.port.out.BookingRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class BookingApiService implements BookingApi {

    private final BookingRepository bookings;

    @Override
    public List<BookingView> findAll(Collection<UUID> bookingIds, UUID promoterId) {
        if (bookingIds.isEmpty()) return List.of();
        return bookings.findAllByPromoter(bookingIds, PromoterId.of(promoterId)).stream().map(BookingApiService::toView).toList();
    }

    private static BookingView toView(Booking booking) {
        List<BookingView.DaySheetLine> lines = booking.getDaySheet() == null ? List.of() : booking.getDaySheet().entries().stream()
                .map(entry -> new BookingView.DaySheetLine(entry.time(), entry.type().name(), entry.label(), entry.notes())).toList();
        return new BookingView(booking.getId().value(), booking.getVenue().name(), booking.getVenue().territory().city(),
                booking.getEventDate(), lines);
    }
}
