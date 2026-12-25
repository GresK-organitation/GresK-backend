package com.gresk.modules.booking.application.usecase;

import com.gresk.modules.booking.application.dto.BookingDetails;
import com.gresk.modules.booking.application.port.in.ListBookingsUseCase;
import com.gresk.modules.booking.application.query.ListBookingsQuery;
import com.gresk.modules.booking.domain.model.Booking;
import com.gresk.modules.booking.domain.port.out.BookingRepository;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListBookingsService implements ListBookingsUseCase {

    private final BookingRepository bookings;
    private final OwnedBookings ownedBookings;

    @Override
    public PageResult<BookingDetails> execute(ListBookingsQuery query) {
        PageResult<Booking> found = bookings.findPage(PromoterId.of(query.promoterId()), query.range(), query.status(), query.page());
        return new PageResult<>(ownedBookings.details(found.content()), found.query(), found.total());
    }
}
