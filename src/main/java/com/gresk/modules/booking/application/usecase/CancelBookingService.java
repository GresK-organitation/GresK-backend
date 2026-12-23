package com.gresk.modules.booking.application.usecase;

import com.gresk.modules.booking.application.command.CancelBookingCommand;
import com.gresk.modules.booking.application.dto.BookingDetails;
import com.gresk.modules.booking.application.port.in.CancelBookingUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CancelBookingService implements CancelBookingUseCase {

    private final OwnedBookings ownedBookings;

    @Override
    public BookingDetails execute(CancelBookingCommand command) {
        return ownedBookings.change(command.bookingId(), command.promoterId(), booking -> booking.cancel(command.reason()));
    }
}
