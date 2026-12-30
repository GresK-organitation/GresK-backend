package com.gresk.modules.booking.application.usecase;

import com.gresk.modules.booking.application.dto.BookingDetails;
import com.gresk.modules.booking.application.port.in.GetBookingUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetBookingService implements GetBookingUseCase {

    private final OwnedBookings ownedBookings;

    @Override
    public BookingDetails execute(UUID bookingId, UUID promoterId) {
        return ownedBookings.details(ownedBookings.find(bookingId, promoterId));
    }
}
