package com.gresk.modules.booking.application.usecase;

import com.gresk.modules.booking.application.command.RescheduleBookingCommand;
import com.gresk.modules.booking.application.dto.BookingDetails;
import com.gresk.modules.booking.application.port.in.RescheduleBookingUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class RescheduleBookingService implements RescheduleBookingUseCase {

    private final OwnedBookings ownedBookings;

    @Override
    public BookingDetails execute(RescheduleBookingCommand command) {
        return ownedBookings.change(command.bookingId(), command.promoterId(),
                booking -> booking.reschedule(command.newEventDate(), command.reason()));
    }
}
