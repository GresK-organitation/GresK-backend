package com.gresk.modules.booking.application.port.in;

import com.gresk.modules.booking.application.command.CancelBookingCommand;
import com.gresk.modules.booking.application.dto.BookingDetails;

public interface CancelBookingUseCase {

    BookingDetails execute(CancelBookingCommand command);
}
