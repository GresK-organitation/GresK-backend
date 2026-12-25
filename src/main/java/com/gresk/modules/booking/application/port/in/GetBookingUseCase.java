package com.gresk.modules.booking.application.port.in;

import com.gresk.modules.booking.application.dto.BookingDetails;

import java.util.UUID;

public interface GetBookingUseCase {

    BookingDetails execute(UUID bookingId, UUID promoterId);
}
